package beeconnect.service;

import java.util.List;
import beeconnect.entities.Notes;

public interface NotesService {
    List<Notes> findByRucheId(Long rucheId);
    Notes addByRucheId(Long rucheId, Notes note);
    Notes update(Long id, Notes updatedNote);
    void delete(Long noteId);
}
