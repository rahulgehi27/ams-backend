/**
 * External services integration layer.
 * <p>
 * Place HTTP clients, third-party API wrappers, and resilience-pattern
 * implementations (retry, circuit breaker) in this package.
 * <p>
 * Each external service should have:
 * <ul>
 *   <li>An interface defining the contract</li>
 *   <li>An implementation with proper error handling and resilience</li>
 *   <li>A dedicated configuration class if needed</li>
 * </ul>
 */
package com.ams.external;
