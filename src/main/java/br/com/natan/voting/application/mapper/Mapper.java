package br.com.natan.voting.application.mapper;

public interface Mapper<I, O> {
    O map(I input);
}
