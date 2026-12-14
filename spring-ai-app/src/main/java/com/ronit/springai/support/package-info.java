/**
 * Customer-support chat (Day 5): its own ChatClient ({@code supportChatClient}), a service and
 * {@code POST /support}. Used to learn the advisor chain: {@code SimpleLoggerAdvisor} and a custom
 * {@code PiiRedactionAdvisor} that masks emails and phone numbers before the model sees them.
 */
package com.ronit.springai.support;
