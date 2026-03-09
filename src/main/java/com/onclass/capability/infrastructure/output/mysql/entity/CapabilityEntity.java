package com.onclass.capability.infrastructure.output.mysql.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("capabilities")
public class CapabilityEntity {

    @Id
    private Long id;

    @Column("name")
    private String name;

    @Column("normalized_name")
    private String normalizedName;

    @Column("description")
    private String description;

    @Column("technology_ids")
    private String technologyIds;

}
