package org.zorvyn.finance.controller;

import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {

	protected String getCurrentUserEmail() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}
}
