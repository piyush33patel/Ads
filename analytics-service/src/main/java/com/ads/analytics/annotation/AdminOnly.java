package com.ads.analytics.annotation;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import org.springframework.security.access.prepost.PreAuthorize;

@PreAuthorize("isAuthenticated() and hasAuthority('admin')")
@Retention(RUNTIME)
@Target(METHOD)
public @interface AdminOnly {

}