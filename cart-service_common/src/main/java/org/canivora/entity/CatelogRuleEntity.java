package org.canivora.entity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import javax.persistence.*;

import org.canivora.enums.ActionType;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_catelog_rule")
public class CatelogRuleEntity {

	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "catelog_rule_sequence")
    @GenericGenerator(name = "catelog_rule_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
    		@org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
    		@org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CAT"),
    		@org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "catelog_rule_id")
    private String catelogRuleId;

    // General
    
    private String name;

    @Column(length = 500)
    private String description;

    private String conditionType;
    
    // Conditions
    
    @OneToMany(mappedBy = "catelogRule", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<CatelogConditionEntity> conditions;

    @Column(name = "action_type")
    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    
    private Double discountAmount;

    
    private Boolean endOtherRules;

    private Boolean status;

    // Marketing Time
    private LocalDateTime marketingTimeFrom;

    private LocalDateTime marketingTimeTo;
    
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "settings_id", referencedColumnName = "settings_id")  // Ensure correct mapping to foreign key
    private CatelogSettingsEntity settings;

    
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    void before() {
        if (null == this.createdAt) {
            Date in = new Date();
            this.createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        }
        if (null == this.updatedAt) {
            Date in = new Date();
            this.updatedAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        }
    }
}
