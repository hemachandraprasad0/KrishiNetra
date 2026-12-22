import io
import json
from pathlib import Path

import torch
import torch.nn as nn
import torchvision.models as tv_models
import torchvision.transforms as T
from fastapi import FastAPI, File, Form, HTTPException, UploadFile
from fastapi.middleware.cors import CORSMiddleware
from PIL import Image, UnidentifiedImageError

ARTIFACT_DIR = Path(__file__).parent
META_PATH = ARTIFACT_DIR / "metadata.json"
MODEL_PATH = ARTIFACT_DIR / "model.pt"

# Load metadata (required for label mapping). This does not fabricate predictions.
meta = json.loads(META_PATH.read_text(encoding="utf-8"))
labels = meta["class_labels"]

model = None
model_load_error = None


def load_model():
    """Load the trained PyTorch model if available."""
    global model, model_load_error
    if not MODEL_PATH.exists():
        model_load_error = f"Model file not found at {MODEL_PATH}. Inference is not configured."
        return
    try:
        m = tv_models.resnet50(weights=None)
        m.fc = nn.Linear(m.fc.in_features, len(labels))
        state = torch.load(MODEL_PATH, map_location="cpu", weights_only=True)
        m.load_state_dict(state, strict=True)
        m.eval()
        model = m
        model_load_error = None
    except Exception as e:
        model = None
        model_load_error = f"Failed to load model: {e}"


load_model()

transform = T.Compose([
    T.Resize((meta["image_size"], meta["image_size"])),
    T.ToTensor(),
    T.Normalize(mean=meta["normalization_mean"], std=meta["normalization_std"]),
])

app = FastAPI(title="KrishiNetra AI Service", version=meta.get("model_version", "1.0.0"))

# Allow local dev frontends/tools; Java backend calls server-side so CORS is not required there.
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health")
def health():
    return {
        "status": "ok" if model is not None else "model_not_loaded",
        "model_loaded": model is not None,
        "model_name": meta.get("model_name"),
        "model_version": meta.get("model_version"),
        "supported_crops": meta.get("supported_crops", []),
        "class_count": len(labels),
        "error": model_load_error,
    }


@app.get("/api/v1/metadata")
def get_metadata():
    # Expose non-sensitive model metadata for the Java backend / debugging.
    return {
        "model_name": meta.get("model_name"),
        "model_version": meta.get("model_version"),
        "supported_crops": meta.get("supported_crops", []),
        "confidence_threshold": meta.get("confidence_threshold"),
        "class_labels": labels,
    }


def _parse_label(label: str):
    # Labels are in format crop__disease
    if "__" in label:
        crop, disease = label.split("__", 1)
        return crop, disease
    return "unknown", label


@app.post("/api/v1/predict-leaf")
async def predict_leaf(crop_code: str = Form(""), file: UploadFile = File(...)):
    if model is None:
        raise HTTPException(
            status_code=503,
            detail={
                "message": "AI inference is not configured. Model could not be loaded.",
                "error": model_load_error,
            },
        )

    try:
        content = await file.read()
        img = Image.open(io.BytesIO(content)).convert("RGB")
    except UnidentifiedImageError:
        raise HTTPException(status_code=400, detail="Invalid image file.")
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Could not read image: {e}")

    tensor = transform(img).unsqueeze(0)
    with torch.inference_mode():
        probs = torch.softmax(model(tensor), dim=1).squeeze(0)
        idx = int(torch.argmax(probs).item())
        conf = float(probs[idx].item())

    label = labels[idx]
    predicted_crop, disease_name = _parse_label(label)

    # crop_code is accepted from client (Java backend). We return it back for traceability.
    # We also return the model's predicted crop parsed from label; Java can decide how to display.
    return {
        "class_label": label,
        "crop_code": crop_code,
        "predicted_crop": predicted_crop,
        "disease_name": disease_name,
        "confidence": round(conf, 4),
        "confidence_percent": round(conf * 100, 2),
        "model_name": meta["model_name"],
        "model_version": meta["model_version"],
    }

#svk
