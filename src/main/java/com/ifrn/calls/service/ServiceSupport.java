package com.ifrn.calls.service;

import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import java.util.Optional;

final class ServiceSupport {

  private ServiceSupport() {}

  static <T> T required(Optional<T> value, String resource) {
    return value.orElseThrow(() ->
      new RecursoNaoEncontradoException(resource + " não encontrado")
    );
  }

}
