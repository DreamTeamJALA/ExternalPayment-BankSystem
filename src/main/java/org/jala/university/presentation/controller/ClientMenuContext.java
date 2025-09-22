package org.jala.university.presentation.controller;

import lombok.Builder;
import lombok.Data;
import org.jala.university.application.dto.UserDto;
import org.jala.university.commons.presentation.ViewContext;

/**
 * Context data for the client menu view.
 * Contains the current authenticated user information.
 */
@Data
@Builder
public class ClientMenuContext implements ViewContext {
    private final UserDto user;
}
