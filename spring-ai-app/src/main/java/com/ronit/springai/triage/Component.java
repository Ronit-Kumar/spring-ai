package com.ronit.springai.triage;

/** The part of the system the ticket is about. UNKNOWN is the honest answer when the ticket does not say. */
public enum Component {
	API, DATABASE, AUTH, UI, PAYMENTS, INFRA, UNKNOWN
}
