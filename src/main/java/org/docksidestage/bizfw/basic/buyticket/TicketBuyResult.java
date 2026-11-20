package org.docksidestage.bizfw.basic.buyticket;

// TODO nakamura JavaDocを。(authorだけじゃなく、一行概要も欲しいところ) by jflute (2026/11/20)
public class TicketBuyResult {

    private final Ticket ticket;
    private final int change;

    public TicketBuyResult(Ticket ticket, int change) {
        this.ticket = ticket;
        this.change = change;
    }

    public Ticket getTicket() {
        return (ticket);
    }

    public int getChange() {
        return (change);
    }
}
