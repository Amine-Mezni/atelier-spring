package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    Reservation creerReservation(Reservation reservation);
    List<Reservation> getAllReservations();
    Reservation getReservationById(Long idReservation);
    Reservation modifierReservation(Long idReservation, Reservation reservation);
    void annulerReservation(Long idReservation);
    List<Reservation> getReservationsParClient(Long idClient);

    // --- Atelier Keyword (Week 9) ---
    List<Reservation> rechercherReservationsDebutApres(LocalDate date);
    List<Reservation> rechercherReservationsFinAvant(LocalDate date);

    // --- Atelier JPQL (Week 10) ---
    List<Reservation> getReservationsByClientJPQL(Long idClient);
}
