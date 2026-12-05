package ma.fstt.atelier6.dto;

import java.util.List;

/** Input GraphQL pour la creation d'un utilisateur. */
public record CreateUserInput(String username,
                              String email,
                              String password,
                              String firstName,
                              String lastName,
                              Boolean enabled,
                              List<Long> roleIds) {
}
