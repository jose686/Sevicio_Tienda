package com.joserodriguezdeveloper.tienda.dto;

import lombok.Data;

@Data
public class ProductoDetalleDTO {
    private String nombreComercial;
    private String descripcionCorta;
    private String descripcionLarga;
    private String slug;
}