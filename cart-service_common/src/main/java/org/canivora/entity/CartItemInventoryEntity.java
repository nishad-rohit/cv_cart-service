package org.canivora.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_item_cart_inventory")
public class CartItemInventoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cart_inventory_sequence")
    @GenericGenerator(name = "cart_inventory_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "CIN"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
    @Column(name = "cart_item_inventory_id")
    private String cartItemInventoryId;

    @Column(name = "qty", nullable = false)
    private int qty;

    @Column(name = "inventory_source_id")
    private String inventorySourceId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_item_id", referencedColumnName = "cart_item_id")
    @JsonIgnore
    private CartItemEntity cartItem;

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