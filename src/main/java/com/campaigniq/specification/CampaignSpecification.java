
package com.campaigniq.specification;

import org.springframework.data.jpa.domain.Specification;

import com.campaigniq.CampaignStatus;
import com.campaigniq.entity.Campaign;

public class CampaignSpecification {

    public static Specification<Campaign> hasCampaignName(String name) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("campaignName")),
                        "%" + name.toLowerCase() + "%"
                );
    }

    public static Specification<Campaign> hasStatus(CampaignStatus status) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("status"),
                        status
                );
    }
}
