package com.joserodriguezdeveloper.tienda.modelo;

public enum EstadoProducto {
    DESCARGADO,  // Recién llegado de la API externa, nadie lo ve aún
    BORRADOR,    // Lo estás editando (cambiando precio, fotos, etc.)
    PUBLICADO,   // Visible en la web y listo para vender
    OCULTO       // Ya no quieres venderlo o no hay stock
}

