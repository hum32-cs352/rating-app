package domain.project;

import domain.Student;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Team {

    private final String teamId;
    private final List<Student> members;

    public Team(String teamId, List<Student> teamMates) {

        // Check 1: team ID must not be empty or have extra spaces
        if (teamId == null || teamId.isBlank() || !teamId.equals(teamId.trim())) {
            throw new IllegalArgumentException("Invalid team ID");
        }

        // Check 2: list must exist and have at least one student
        if (teamMates == null || teamMates.isEmpty()) {
            throw new IllegalArgumentException("Team must have at least one member");
        }

        // Check 3: no null student and no repeated seat number
        Set<String> seats = new HashSet<>();
        for (Student s : teamMates) {
            if (s == null) {
                throw new IllegalArgumentException("Team member cannot be null");
            }
            if (!seats.add(s.getSeatNo())) {
                throw new IllegalArgumentException("Duplicate seat number");
            }
        }

        this.teamId = teamId;
        this.members = List.copyOf(teamMates);
    }


    public String getTeamId() {
        return teamId;
    }

    public List<Student> getMembers() {
        return members;
    }
        public boolean hasMember(Student s) {
        if (s == null) {
            return false;
        }
        for (Student m : members) {
            if (m.getSeatNo().equals(s.getSeatNo())) {
                return true;
            }
        }
        return false;
    }
}