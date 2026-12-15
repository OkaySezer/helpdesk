package edu.mcbu.helpdesk.ticket;

/** The user performing an action on a ticket: a username and a role. */
public record Actor(String username, Role role) {
}
