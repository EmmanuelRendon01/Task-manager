package com.taskmanager.application.port.out;

import java.util.UUID;

/**
 * Port for getting the current authenticated user.
 */
public interface CurrentUserPort {

    UUID getCurrentUserId();
}
