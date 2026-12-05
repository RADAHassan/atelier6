package ma.fstt.atelier6.dto;

import java.util.List;

/** Input GraphQL pour la modification d'un utilisateur (champs null = inchanges). */
public record UpdateUserInput(String email,
                              String password,
                              String firstName,
                              String lastName,
                              Boolean enabled,
                              List<Long> roleIds) {
}
