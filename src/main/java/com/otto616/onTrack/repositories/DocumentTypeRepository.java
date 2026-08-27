package com.otto616.onTrack.repositories;

import com.otto616.onTrack.models.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentTypeRepository extends JpaRepository<DocumentType, Long> {

    // Used to build the shared, auto-applied catalog for a provider type.
    // Excludes documents created as "specific" to a single worker/machinery/provider.
    java.util.List<DocumentType> findByProviderTypeAndCustomFalse(com.otto616.onTrack.models.Enums.ProviderType clientType);

    // Used by the catalog page listing: shows only the general, shared catalog
    // entries (the "specific" ones created per worker/machinery/provider are
    // hidden there, since they don't belong to the shared catalog).
    java.util.List<DocumentType> findByCustomFalse();

}