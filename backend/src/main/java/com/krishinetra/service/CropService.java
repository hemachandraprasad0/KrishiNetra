package com.krishinetra.service;

import com.krishinetra.dao.CropDao;
import com.krishinetra.exception.ResourceNotFoundException;
import com.krishinetra.exception.ValidationException;
import com.krishinetra.model.Crop;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CropService {
    private final CropDao cropDao;

    public CropService(CropDao cropDao) {
        this.cropDao = cropDao;
    }

    public List<Crop> listAll() {
        return cropDao.findAll();
    }

    public Crop getById(int id) {
        return cropDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("Crop not found."));
    }

    public Crop getByCode(String code) {
        return cropDao.findByCode(code).orElseThrow(() -> new ResourceNotFoundException("Crop not found."));
    }

    public Crop create(Crop crop) {
        validate(crop);
        int id = cropDao.save(crop);
        crop.setId(id);
        return crop;
    }

    public Crop update(int id, Crop crop) {
        crop.setId(id);
        validate(crop);
        if (!cropDao.update(crop)) throw new ResourceNotFoundException("Crop not found.");
        return crop;
    }

    public void delete(int id) {
        if (!cropDao.deleteById(id)) throw new ResourceNotFoundException("Crop not found.");
    }

    private void validate(Crop crop) {
        if (crop.getCropCode() == null || crop.getCropCode().isBlank()) throw new ValidationException("Crop code is required.");
        if (crop.getNameEn() == null || crop.getNameEn().isBlank()) throw new ValidationException("English name is required.");
        if (crop.getNameKn() == null || crop.getNameKn().isBlank()) throw new ValidationException("Kannada name is required.");
    }
}
