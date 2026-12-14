package com.ifrn.calls.service;

import com.ifrn.calls.api.response.PageResponse;
import com.ifrn.calls.exception.RecursoNaoEncontradoException;
import java.util.Optional;
import org.springframework.data.domain.Page;

final class ServiceSupport {

  private ServiceSupport() {}

  static <T> T required(Optional<T> value, String resource) {
    return value.orElseThrow(() ->
      new RecursoNaoEncontradoException(resource + " não encontrado")
    );
  }

  static <T> PageResponse<T> page(Page<T> page) {
    return new PageResponse<>(
      page.getContent(),
      page.getNumber(),
      page.getSize(),
      page.getTotalElements(),
      page.getTotalPages()
    );
  }
}
