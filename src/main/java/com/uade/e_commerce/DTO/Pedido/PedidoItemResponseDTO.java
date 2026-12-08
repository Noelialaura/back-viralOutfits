package com.uade.e_commerce.DTO.Pedido;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PedidoItemResponse", description = "Detalle histórico de un ítem incluido en un pedido")
public class PedidoItemResponseDTO {

    @Schema(description = "ID del renglón del pedido", example = "31")
    private Long id;

    @Schema(description = "ID de la variante de producto comprada", example = "101")
    private Long varianteProductoId;

    @Schema(description = "Nombre del producto al momento de la compra", example = "Hoodie Oversize Heavyweight")
    private String nombreProducto;

    @Schema(description = "Talle comprado", example = "L")
    private String talla;

    @Schema(description = "Color comprado", example = "Negro")
    private String color;

    @Schema(description = "Precio unitario congelado al momento de la compra", example = "68990.0")
    private Double precioUnitario;

    @Schema(description = "Cantidad comprada", example = "2")
    private Integer cantidad;

    @Schema(description = "Subtotal del renglón", example = "137980.0")
    private Double subtotal;
}