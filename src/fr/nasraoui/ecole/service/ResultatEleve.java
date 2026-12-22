package fr.nasraoui.ecole.service;

import fr.nasraoui.ecole.model.scolaire.Eleve;

import java.util.Optional;

/** Moyenne générale d'un élève et son rang dans la classe (absents si la moyenne n'est pas calculable). */
public record ResultatEleve(Eleve eleve, Optional<Double> moyenne, Optional<Integer> rang) {
}
