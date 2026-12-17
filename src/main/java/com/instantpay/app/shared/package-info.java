/**
 * Cross-cutting web infrastructure (error payloads, fallback handler).
 * Open module: every module may use its types.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.instantpay.app.shared;

import org.springframework.modulith.ApplicationModule;
