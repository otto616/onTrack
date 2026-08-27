package com.otto616.onTrack.models;

import jakarta.persistence.*;

@Entity
public class DocumentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Enums.DocumentCategory category;

    @Enumerated(EnumType.STRING)
    private Enums.ProviderType providerType;

    private boolean expires;

    private String verificationUrl;

    // Document specific to a single worker/machinery/provider (not part of the
    // shared catalog matched by provider type), so it is never auto-applied
    // to any other worker, machine or company.
    @Column(name = "is_custom", nullable = false, columnDefinition = "boolean default false")
    private boolean custom = false;

    public DocumentType() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Enums.DocumentCategory getCategory() { return category; }
    public void setCategory(Enums.DocumentCategory category) { this.category = category; }

    public Enums.ProviderType getProviderType() { return providerType; }
    public void setProviderType(Enums.ProviderType clientType) { this.providerType = clientType; }

    public boolean isExpires() { return expires; }
    public void setExpires(boolean expires) { this.expires = expires; }

    public String getVerificationUrl() { return verificationUrl; }
    public void setVerificationUrl(String verificationUrl) { this.verificationUrl = verificationUrl; }

    public boolean isCustom() { return custom; }
    public void setCustom(boolean custom) { this.custom = custom; }
}