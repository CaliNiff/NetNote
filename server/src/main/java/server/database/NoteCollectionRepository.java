package server.database;

import commons.NoteCollection;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

// This class doesn't have much of a purpose, yet, it's just so my intelliJ doesn't go bananas because of a stupid import
public class NoteCollectionRepository implements INoteCollectionRepository{
    @Override
    public void flush() {

    }

    @Override
    public <S extends NoteCollection> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends NoteCollection> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<NoteCollection> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> longs) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public NoteCollection getOne(Long aLong) {
        return null;
    }

    @Override
    public NoteCollection getById(Long aLong) {
        return null;
    }

    @Override
    public NoteCollection getReferenceById(Long aLong) {
        return null;
    }

    @Override
    public <S extends NoteCollection> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends NoteCollection> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends NoteCollection> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends NoteCollection> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public List<NoteCollection> findAllByCollectionName(String query) {
        return List.of();
    }

    @Override
    public <S extends NoteCollection> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends NoteCollection> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends NoteCollection, R> R findBy(Example<S> example,
                                                  Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public <S extends NoteCollection> S save(S entity) {
        return null;
    }

    @Override
    public <S extends NoteCollection> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<NoteCollection> findById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(Long aLong) {
        return false;
    }

    @Override
    public List<NoteCollection> findAll() {
        return List.of();
    }

    @Override
    public List<NoteCollection> findAllById(Iterable<Long> longs) {
        return List.of();
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public void delete(NoteCollection entity) {

    }

    @Override
    public void deleteAllById(Iterable<? extends Long> longs) {

    }

    @Override
    public void deleteAll(Iterable<? extends NoteCollection> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<NoteCollection> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<NoteCollection> findAll(Pageable pageable) {
        return null;
    }
}
