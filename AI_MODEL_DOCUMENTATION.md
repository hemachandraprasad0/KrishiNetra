# AI Model Documentation

## Existing service reused

The project already contained a Python FastAPI AI server in `ai-server/`. It was reused, not replaced. The original inference endpoint remains:

```
POST /api/v1/predict-leaf
```

Fields:

- `crop_code`: crop code string, e.g. `tomato`
- `file`: leaf image upload

## Changes made incrementally

`ai-server/server.py` was improved with:

- `/health` endpoint reporting whether the model loaded and any load error
- `/api/v1/metadata` endpoint exposing non-sensitive metadata
- CORS middleware for local tooling
- clear 503 response when model inference is not configured
- invalid-image handling
- additional returned fields: `predicted_crop`, `disease_name`, `confidence_percent`

No prediction values, accuracy values, or labels were invented.

## Model facts from `metadata.json`

| Field | Value |
|---|---|
| Model name | `krishinetra-resnet50` |
| Model version | `1.0.0` |
| Architecture | ResNet-50 |
| Task | disease |
| Input size | 224?224 |
| Normalization mean | `[0.485, 0.456, 0.406]` |
| Normalization std | `[0.229, 0.224, 0.225]` |
| Class count | 38 |
| Confidence threshold field | `0.7` |
| Calibration flag | `calibration_evaluated: true` |

The label format is `crop__disease`. The server parses this into `predicted_crop` and `disease_name` for Java/React display.

## Dataset

The project provides `model.pt` and `metadata.json`, but **no dataset files, dataset manifest, source URL, or datasheet were provided**. Therefore:

- The exact dataset used for training is **unknown** from the available files.
- Do not claim a specific dataset name unless the training record is supplied.
- For a college submission, attach a dataset sheet listing source, classes, image counts, splits, and licence.

## Licence

No licence file or licence field was found for the model weights or the dataset. Treat the licence as **unverified**. Before publishing or distributing:

1. Confirm the licence of `model.pt`.
2. Confirm the licence of every dataset image source.
3. Add a `LICENSE`/`MODEL_LICENSE` file with the verified terms.

## Training process

A training script was **not included** in the project. From metadata, the following is known:

- Architecture: ResNet-50 with final fully connected layer replaced for 38 classes.
- Input preprocessing: resize to 224?224, convert to tensor, normalize with ImageNet-style mean/std.
- Weights file: `model.pt`, loaded with `weights_only=True`.

To make the work reproducible, add a training script that documents:

- dataset split strategy (train/validation/test)
- optimizer, learning rate, epochs, batch size
- augmentation and preprocessing
- seed and hardware
- checkpoint selection rule

## Evaluation requirements

No evaluation report was provided in the repository. The metadata flag `calibration_evaluated: true` is a declaration only; it is not an accuracy claim.

Before reporting accuracy, evaluate on a held-out test set and record:

- overall accuracy
- per-class precision, recall and F1-score
- confusion matrix
- top-1 and top-3 accuracy if applicable
- calibration curve / reliability diagram and ECE
- performance on real farmer photos separate from dataset images
- model version and dataset version used

KrishiNetra displays only the model's returned confidence. Recommendations are rule-based guidance and are not a laboratory diagnosis.
