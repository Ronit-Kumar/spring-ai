/**
 * Chat with long-term memory (Day 6): conversations are stored in Postgres, keyed by the user's
 * email. A custom {@code ChatMemory} keeps the history short by replacing old messages with a
 * summary written by a small local model (Docker Model Runner); the answers themselves come from
 * OpenAI.
 */
package com.ronit.springai.memory;
