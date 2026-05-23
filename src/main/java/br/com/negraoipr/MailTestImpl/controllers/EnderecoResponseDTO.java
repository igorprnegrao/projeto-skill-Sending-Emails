package br.com.negraoipr.MailTestImpl.controllers;

import br.com.negraoipr.MailTestImpl.entities.Endereco;

public record EnderecoResponseDTO(

        String contato,
        String logradouro,
        String bairro,
        String cidade,
        String uf
) {
    public EnderecoResponseDTO(Endereco endereco){
        this(
                endereco.getContato(),
                endereco.getLogradouro(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getUf()
        );
    }
}
