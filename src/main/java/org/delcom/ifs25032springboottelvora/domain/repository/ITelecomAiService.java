package org.delcom.ifs25032springboottelvora.domain.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import java.util.List;

public interface ITelecomAiService {
    /** @param providerNames daftar provider yang dikenal sistem; AI diminta hanya memakai nama-nama ini. */
    List<AiPackageRecommendation> recommendPackages(String prompt, List<String> providerNames)
            throws DomainException;
}
