package org.canivora.entity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.PrePersist;
import javax.persistence.Table;

import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tbl_catelog_condition")
public class CatelogConditionEntity {

	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "condition_sequence")
    @GenericGenerator(name = "condition_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
    		@org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
    		@org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CON"),
    		@org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "condition_id")
    private String condition_id;
	
	private String attributeType;
    
    private String attribute;

    private String conditionType; // Renamed "condition" to "conditionType" to avoid reserved keyword conflicts.

    private String value;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catelog_rule_id", referencedColumnName = "catelog_rule_id")
    private CatelogRuleEntity catelogRule;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_rule_id", referencedColumnName = "cart_rule_id")
    private CartRuleEntity cartRule;
    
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