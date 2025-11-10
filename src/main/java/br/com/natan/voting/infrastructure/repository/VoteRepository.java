package br.com.natan.voting.infrastructure.repository;

import br.com.natan.voting.domain.model.Session;
import br.com.natan.voting.domain.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findVoteBySessionAndAssociateId(Session session, String associateId);
    long countVotesBySessionAndVote(Session session, Boolean vote);
}
