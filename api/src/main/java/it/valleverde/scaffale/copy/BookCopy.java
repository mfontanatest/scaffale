package it.valleverde.scaffale.copy;

public record BookCopy(String inventoryNumber, String isbn, String shelf, CopyStatus status) {}
