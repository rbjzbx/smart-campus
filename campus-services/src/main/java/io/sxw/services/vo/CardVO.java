package io.sxw.services.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardVO {
    private Double balance;
    private Integer lost; // 0/1
}