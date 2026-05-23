package br.com.negraoipr.MailTestImpl.controllers.exceptions;

import br.com.negraoipr.MailTestImpl.entities.Endereco;

public class ContatoAlreadyExistsException extends RuntimeException {
    public ContatoAlreadyExistsException(String contato) {
        super("Conflito de Cadastro: O telefone " + contato + " já está vinculado a um gabinete ativo.");
    }
}
