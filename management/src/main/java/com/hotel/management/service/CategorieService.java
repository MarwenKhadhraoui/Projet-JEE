package com.hotel.management.service;

import com.hotel.management.dto.request.CategorieRequest;
import com.hotel.management.dto.response.CategorieResponse;

import com.hotel.management.entity.Categorie;

import com.hotel.management.exception.BusinessException;
import com.hotel.management.exception.DuplicateResourceException;
import com.hotel.management.exception.ResourceNotFoundException;

import com.hotel.management.mapper.CategorieMapper;

import com.hotel.management.repository.CategorieRepository;
import com.hotel.management.repository.ChambreRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategorieService {

    private final CategorieRepository categorieRepository;

    private final ChambreRepository chambreRepository;

    private final CategorieMapper categorieMapper;

    @Transactional
    public CategorieResponse create(CategorieRequest request) {

        String nom = request.getNom().trim();

        if (categorieRepository.existsByNomIgnoreCase(nom)) {

            throw new DuplicateResourceException(
                    "La catégorie " + nom + " existe déjà."
            );
        }

        Categorie categorie = categorieMapper.toEntity(request);

        Categorie savedCategorie =
                categorieRepository.save(categorie);

        return categorieMapper.toResponse(savedCategorie);
    }

    public List<CategorieResponse> getAll() {

        return categorieRepository.findAll()
                .stream()
                .map(categorieMapper::toResponse)
                .toList();
    }


    public CategorieResponse getById(Long id) {

        Categorie categorie = findEntityById(id);

        return categorieMapper.toResponse(categorie);
    }

    @Transactional
    public CategorieResponse update(
            Long id,
            CategorieRequest request) {

        Categorie categorie = findEntityById(id);

        String nom = request.getNom().trim();

        if (categorieRepository
                .existsByNomIgnoreCaseAndIdNot(nom, id)) {

            throw new DuplicateResourceException(
                    "Une autre catégorie possède déjà ce nom."
            );
        }

        categorieMapper.updateEntity(categorie, request);

        Categorie updatedCategorie =
                categorieRepository.save(categorie);

        return categorieMapper.toResponse(updatedCategorie);
    }



    @Transactional
    public void delete(Long id) {

        Categorie categorie = findEntityById(id);

        if (chambreRepository.existsByCategorie_Id(id)) {

            throw new BusinessException(
                    "Impossible de supprimer cette catégorie "
                            + "car elle est associée à des chambres."
            );
        }

        categorieRepository.delete(categorie);
    }


    public List<CategorieResponse> getByCapacite(
            Integer capacite) {

        if (capacite == null || capacite < 1) {

            throw new BusinessException(
                    "La capacité doit être supérieure à zéro."
            );
        }

        return categorieRepository
                .findByCapaciteGreaterThanEqual(capacite)
                .stream()
                .map(categorieMapper::toResponse)
                .toList();
    }




    public List<CategorieResponse> getByPrix(
            BigDecimal prixMin,
            BigDecimal prixMax) {

        if (prixMin == null || prixMax == null) {

            throw new BusinessException(
                    "Les prix minimum et maximum sont obligatoires."
            );
        }

        if (prixMin.compareTo(BigDecimal.ZERO) < 0
                || prixMax.compareTo(BigDecimal.ZERO) < 0) {

            throw new BusinessException(
                    "Les prix ne peuvent pas être négatifs."
            );
        }

        if (prixMin.compareTo(prixMax) > 0) {

            throw new BusinessException(
                    "Le prix minimum ne peut pas être "
                            + "supérieur au prix maximum."
            );
        }

        return categorieRepository
                .findByPrixNuitBetween(prixMin, prixMax)
                .stream()
                .map(categorieMapper::toResponse)
                .toList();
    }

    public List<CategorieResponse> getAllOrderByPrix() {

        return categorieRepository
                .findAllByOrderByPrixNuitAsc()
                .stream()
                .map(categorieMapper::toResponse)
                .toList();
    }

    private Categorie findEntityById(Long id) {

        return categorieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Catégorie introuvable avec l'id : " + id
                        )
                );
    }
}