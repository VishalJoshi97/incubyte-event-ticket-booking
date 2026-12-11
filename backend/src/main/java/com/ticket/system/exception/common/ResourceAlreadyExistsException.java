package com.ticket.system.exception.common;

public class ResourceAlreadyExistsException extends RuntimeException {

  public ResourceAlreadyExistsException(String resource) {
    super(resource + " already exists.");
  }
}
