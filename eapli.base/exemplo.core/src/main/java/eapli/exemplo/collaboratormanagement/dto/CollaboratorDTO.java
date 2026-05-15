package eapli.exemplo.collaboratormanagement.dto;

import eapli.framework.representations.dto.DTO;

@DTO
public class CollaboratorDTO {

    public final String systemUsername;
    public final String positionTitle;
    public final String email;
    public final String phoneNumber;

    public CollaboratorDTO(final String systemUsername, final String positionTitle,
                           final String email, final String phoneNumber) {
        this.systemUsername = systemUsername;
        this.positionTitle = positionTitle;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return systemUsername + " | " + email + " | " + phoneNumber;
    }
}
