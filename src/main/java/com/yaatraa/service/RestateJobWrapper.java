package com.yaatraa.service;

import dev.restate.sdk.Context;
import dev.restate.sdk.common.TerminalException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class RestateJobWrapper {

  private static final Logger LOGGER = LoggerFactory.getLogger(RestateJobWrapper.class);

  private RestateJobWrapper() {}

  @FunctionalInterface
  public interface JobExecution {
    void execute() throws Exception;
  }

  public static void runAsSystem(Context ctx, JobExecution jobExecution) {
    try {
      UsernamePasswordAuthenticationToken auth =
          new UsernamePasswordAuthenticationToken(
              "system",
              null,
              java.util.List.of(new SimpleGrantedAuthority("ROLE_SYSTEM")));
      SecurityContextHolder.getContext().setAuthentication(auth);
      jobExecution.execute();
    } catch (TerminalException e) {
      throw e;
    } catch (Exception e) {
      LOGGER.error("Restate job failed: {}", e.getMessage(), e);
      throw new TerminalException("Restate handler failed: " + e.getMessage());
    } finally {
      SecurityContextHolder.clearContext();
    }
  }
}
