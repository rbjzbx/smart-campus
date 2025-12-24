package io.sxw.services.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardTxnVO {
    private String type;
    private Double amount;
    private LocalDateTime time;
}