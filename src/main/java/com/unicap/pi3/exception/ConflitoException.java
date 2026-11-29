package com.unicap.pi3.exception;

import java.util.List;
import org.springframework.http.HttpStatus;

public class ConflitoException extends NegocioException {

    public ConflitoException(String mensagem) {
        super(HttpStatus.CONFLICT, mensagem);
    }

    public ConflitoException(String mensagem, List<CampoErroDTO> campos) {
        super(HttpStatus.CONFLICT, mensagem, campos);
    }
}
