import {ArrowLeftRight, Plus, Search, X} from 'lucide-react'

export const genres = {
    ROCK: 'Рок', JAZZ: 'Джаз', ELECTRONIC: 'Электроника', HIP_HOP: 'Хип-хоп',
    POP: 'Поп', SOUL: 'Соул', OTHER: 'Другое'
}

export const grades = {
    M: 'Новая', NM: 'Как новая', VG_PLUS: 'Минимальный износ', VG: 'Есть потёртости', G: 'Заметный износ'
}

export function grade(value) {
    return value === 'VG_PLUS' ? 'VG+' : value
}

export function Sleeve({vinyl}) {
    const length = Math.max(vinyl.title.length, vinyl.artist.length)
    return <div aria-hidden="true" className={'sleeve cover' + vinyl.cover}>
        <div className="print"><i/><i/><i/><i/><i/><i/></div>
        <div className="type" style={{'--size': length > 18 ? '6cqw' : length > 10 ? '9cqw' : '12cqw'}}>
            <b>{vinyl.title}</b><span>{vinyl.artist}</span>
        </div>
    </div>
}

export function Album({vinyl}) {
    return <div className="album">
        <Sleeve vinyl={vinyl}/>
        <div>
            <strong>{vinyl.title}</strong>
            <small>{vinyl.artist} · {vinyl.releaseYear} · {grade(vinyl.grading)}</small>
        </div>
    </div>
}

export function Filters({query, setQuery, genre, setGenre}) {
    return <div className="filters">
        <div className="genres">
            {Object.entries({'': 'Все', ...genres}).map(([key, name]) =>
                <button key={key} aria-pressed={key === genre} onClick={() => setGenre(key)}>{name}</button>
            )}
        </div>
        <div className="search">
            <Search size={19}/>
            <input aria-label="Поиск" placeholder="Исполнитель или альбом" maxLength="200" value={query}
                   onChange={event => setQuery(event.target.value)}/>
            {query && <button aria-label="Очистить" onClick={() => setQuery('')}><X size={17}/></button>}
        </div>
    </div>
}

export function VinylCard({vinyl, mine, onClick}) {
    return <article className="card">
        <div className="art">
            <div className="disc"/>
            <Sleeve vinyl={vinyl}/>
        </div>
        <div className="info">
            <div>
                <h2>{vinyl.title}</h2>
                <p>{vinyl.artist}</p>
            </div>
            <span className="grade" title={grades[vinyl.grading]}>{grade(vinyl.grading)}</span>
        </div>
        <div className="meta">
            {vinyl.releaseYear} · {genres[vinyl.genre]} · {mine ? (vinyl.listed ? 'В каталоге' : 'На полке') : '@' + vinyl.owner}
        </div>
        <button className="action" onClick={onClick}>
            {mine ? (vinyl.listed ? 'Снять с обмена' : 'Выставить на обмен') : <><ArrowLeftRight size={17}/>Обменяться</>}
        </button>
    </article>
}

export function AddButton({onClick}) {
    return <button className="primary" onClick={onClick}><Plus size={19}/>Добавить пластинку</button>
}
