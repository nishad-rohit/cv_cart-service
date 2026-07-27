package org.canivora.entity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.persistence.*;

import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_catelog_settings")
public class CatelogSettingsEntity {
	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "settings_sequence")
    @GenericGenerator(name = "settings_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "SET"),
            @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "settings_id")
    private String settingsId;

    @Column(name = "priority")
    private String priority; // Assuming priority is a string (as per your example)

    @ElementCollection
    @CollectionTable(name = "tbl_catelog_channels", joinColumns = @JoinColumn(name = "settings_id"))
    @Column(name = "channel")
    private List<String> channels; // Multi-select, stored as a list of strings

    @ElementCollection
    @CollectionTable(name = "tbl_catelog_customer_groups", joinColumns = @JoinColumn(name = "settings_id"))
    @Column(name = "customer_group")
    private List<String> customerGroups; // Multi-select, stored as a list of strings

    @Column(name = "status")
    private Boolean status; // Boolean for status
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ElementCollection
    @CollectionTable(name = "tbl_cart_rule_channels", joinColumns = @JoinColumn(name = "settings_id"))
    @Column(name = "channel")
    private List<String> cartChannels;

    @ElementCollection
    @CollectionTable(name = "tbl_cart_rule_customer_groups", joinColumns = @JoinColumn(name = "settings_id"))
    @Column(name = "customer_group")
    private List<String> cartCustomerGroups;

    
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
