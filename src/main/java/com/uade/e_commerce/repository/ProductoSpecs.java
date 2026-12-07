package com.uade.e_commerce.repository;

import org.springframework.data.jpa.domain.Specification;

import com.uade.e_commerce.model.Producto;
import java.util.List;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import com.uade.e_commerce.model.VarianteProducto;


public class ProductoSpecs {
    public static Specification<Producto> categoria(Long categoriaId) {
        return (root, q, cb) -> categoriaId == null ? null
                : cb.equal(root.get("categoria").get("id"), categoriaId);
    }

    public static Specification<Producto> nombreContiene(String texto) {
        return (root, q, cb) -> (texto == null || texto.isBlank()) ? null
                : cb.like(cb.lower(root.get("nombre")), "%" + texto.trim().toLowerCase() + "%");
    }

    public static Specification<Producto> marca(String marca) {
        return (root, q, cb) -> (marca == null || marca.isBlank()) ? null
                : cb.equal(cb.lower(root.get("marca")), marca.trim().toLowerCase());
    }

    public static Specification<Producto> precioMin(Double min) {
        return (root, q, cb) -> min == null ? null : cb.greaterThanOrEqualTo(root.get("precio"), min);
    }

    public static Specification<Producto> precioMax(Double max) {
        return (root, q, cb) -> max == null ? null : cb.lessThanOrEqualTo(root.get("precio"), max);
    }
    public static Specification<Producto> categoriaNombreIn(List<String> nombres) {
    return (root, q, cb) -> (nombres == null || nombres.isEmpty()) ? null
            : root.get("categoria").get("nombre").in(nombres);
}

    public static Specification<Producto> talleIn(List<String> talles) {
    return (root, q, cb) -> {
        if (talles == null || talles.isEmpty()) return null;
        Subquery<Long> sub = q.subquery(Long.class);
        Root<VarianteProducto> v = sub.from(VarianteProducto.class);
        sub.select(v.get("id")).where(cb.equal(v.get("producto"), root), v.get("talle").in(talles));
        return cb.exists(sub);
    };
}

    public static Specification<Producto> colorIn(List<String> colores) {
    return (root, q, cb) -> {
        if (colores == null || colores.isEmpty()) return null;
        Subquery<Long> sub = q.subquery(Long.class);
        Root<VarianteProducto> v = sub.from(VarianteProducto.class);
        sub.select(v.get("id")).where(cb.equal(v.get("producto"), root), v.get("color").in(colores));
        return cb.exists(sub);
    };
}

    public static Specification<Producto> enStock(Boolean enStock) {
    return (root, q, cb) -> {
        if (enStock == null || !enStock) return null;
        Subquery<Long> sub = q.subquery(Long.class);
        Root<VarianteProducto> v = sub.from(VarianteProducto.class);
        sub.select(v.get("id")).where(cb.equal(v.get("producto"), root), cb.greaterThan(v.<Integer>get("stock"), 0));
        return cb.exists(sub);
    };
}
}


