package com.manager.coomanager.customerModule.repositories;

import com.manager.coomanager.shared.domain.enums.Status;
import com.manager.coomanager.shared.domain.person.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonRepository extends JpaRepository<Person, Long> {

    @Query("SELECT COUNT(p) FROM Person p WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)")
    long countByCooperativeId(@Param("cooperativeId") Long cooperativeId);

    @Query("SELECT COUNT(p) FROM Person p WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId) AND p.status = :status")
    long countByCooperativeIdAndStatus(
            @Param("cooperativeId") Long cooperativeId,
            @Param("status") Status status);

    @Query("SELECT p FROM Person p WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)")
    java.util.List<Person> findAllByCooperativeId(@Param("cooperativeId") Long cooperativeId);

    long countByStatus(Status status);

    @Query("SELECT p FROM Person p WHERE " +
            "(:searchTerm IS NULL OR " +
            "LOWER(p.legalName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(p.email.addressEmail) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "TREAT(p AS NaturalPerson).cpf.cpfNumber LIKE CONCAT('%', :searchTerm, '%') OR " +
            "TREAT(p AS JuridicPerson).cnpj.cnpjNumber LIKE CONCAT('%', :searchTerm, '%'))")
    Page<Person> findAllByStatusAndSearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);
}
