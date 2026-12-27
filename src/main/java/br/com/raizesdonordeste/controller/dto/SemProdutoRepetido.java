package br.com.raizesdonordeste.controller.dto;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SemProdutoRepetido.Validador.class)
public @interface SemProdutoRepetido {

    String message() default "Não repita o mesmo produto nos itens.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validador implements ConstraintValidator<SemProdutoRepetido, List<ItemPedidoRequest>> {
        @Override
        public boolean isValid(List<ItemPedidoRequest> itens, ConstraintValidatorContext contexto) {
            if (itens == null) {
                return true;
            }
            Set<Long> vistos = new HashSet<>();
            for (ItemPedidoRequest item : itens) {
                if (item != null && item.produtoId() != null && !vistos.add(item.produtoId())) {
                    return false;
                }
            }
            return true;
        }
    }
}