package beeconnect.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import beeconnect.entities.Notes;
import beeconnect.entities.Ruche;
import beeconnect.repositories.NotesRepository;
import beeconnect.repositories.RucheRepository;

@Service
public class NotesServiceImpl implements NotesService {

    @Autowired
    private NotesRepository notesRepository;

    @Autowired
    private RucheRepository rucheRepository;
    
    @Override
    public List<Notes> findByRucheId(Long rucheId) {
        return notesRepository.findByRuche_RucheIdOrderByDateDesc(rucheId);
    }

    @Override
    public Notes addByRucheId(Long rucheId, Notes note) {
    	Ruche ruche = rucheRepository.findById(rucheId)
                .orElseThrow(() -> new RuntimeException("Ruche not found with id: " + rucheId));
        note.setRuche(ruche);
        return notesRepository.save(note);
    }

    @Override
    public Notes update(Long id, Notes updatedNote) {
        Optional<Notes> existingNoteOptional = notesRepository.findById(id);
        if (existingNoteOptional.isPresent()) {
            Notes existingNote = existingNoteOptional.get();
            existingNote.setDate(updatedNote.getDate());
            existingNote.setObservations(updatedNote.getObservations());
            return notesRepository.save(existingNote);
        } else {
            return null;
        }
    }


    @Override
    public void delete(Long noteId) {
        notesRepository.deleteById(noteId);
    }
}
