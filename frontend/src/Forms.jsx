import {useEffect, useRef, useState} from 'react'
import {X} from 'lucide-react'
import {Album, grades, grade, genres, Sleeve, AddButton} from './Vinyl'

export function Modal({children, close, error}) {
    const ref = useRef(null)
    useEffect(() => {
        const dialog = ref.current
        dialog.showModal()
        return () => dialog.close()
    }, [])
    return <dialog ref={ref} onCancel={close} aria-labelledby="modal-heading"
                   onClick={event => event.target === ref.current && close()}>
        <div className="modal">
            <button className="close" aria-label="Закрыть" onClick={close}><X size={21}/></button>
            {children}
            {error && <p role="alert">{error}</p>}
        </div>
    </dialog>
}

export function AuthForm({onSubmit, demo, busy, resetError}) {
    const [register, setRegister] = useState(false)
    return <form onSubmit={event => {
        event.preventDefault()
        onSubmit(register ? 'register' : 'login', Object.fromEntries(new FormData(event.currentTarget)))
    }}>
        <h2 id="modal-heading">{register ? 'Регистрация' : 'Вход в VinylSwap'}</h2>
        <label>Логин<input name="username" required pattern="[a-zA-Z0-9_]{3,24}"
            title="От 3 до 24 латинских букв, цифр или знаков _" autoComplete="username"/></label>
        <label>Пароль<input type="password" name="password" required minLength="8" maxLength="72"
            placeholder="От 8 символов" autoComplete={register ? 'new-password' : 'current-password'}/></label>
        <button className="primary" disabled={busy}>{register ? 'Создать аккаунт' : 'Войти'}</button>
        <button type="button" onClick={() => {
            setRegister(!register)
            resetError()
        }}>{register ? 'Уже есть аккаунт' : 'Зарегистрироваться'}</button>
        {demo && !register && <>
            <small>Попробовать без регистрации</small>
            <div className="buttons">
                {['mono', 'stereo', 'echo'].map(username => <button type="button" className="action" key={username}
                    disabled={busy} onClick={() => onSubmit('login', {username, password: 'demo1234'})}>@{username}</button>)}
            </div>
        </>}
    </form>
}

export function AddForm({onSubmit, busy}) {
    const [cover, setCover] = useState(0)
    return <form onSubmit={event => {
        event.preventDefault()
        const data = Object.fromEntries(new FormData(event.currentTarget))
        onSubmit({...data, cover, releaseYear: Number(data.releaseYear)})
    }}>
        <h2 id="modal-heading">Новая пластинка</h2>
        <label>Исполнитель<input name="artist" required maxLength="80" pattern=".*\S.*"/></label>
        <label>Альбом<input name="title" required maxLength="100" pattern=".*\S.*"/></label>
        <div className="fields">
            <label>Год выпуска<input name="releaseYear" required type="number" min="1900" max={new Date().getFullYear()}/></label>
            <label>Жанр<select name="genre">{Object.entries(genres).map(([value, name]) =>
                <option key={value} value={value}>{name}</option>)}</select></label>
        </div>
        <label>Состояние<select name="grading" defaultValue="NM">{Object.entries(grades).map(([value, name]) =>
            <option key={value} value={value}>{grade(value)} — {name}</option>)}</select></label>
        <div>Обложка</div>
        <div className="choices">
            {Array.from({length: 8}, (_, i) =>
                <button key={i} type="button" aria-label={'Обложка ' + (i + 1)} aria-pressed={cover === i}
                        onClick={() => setCover(i)}>
                    <Sleeve vinyl={{cover: i, artist: '', title: ''}}/>
                </button>)}
        </div>
        <button className="primary" disabled={busy}>Выставить на обмен</button>
    </form>
}

export function SwapForm({target, collection, add, onSubmit, busy}) {
    const available = collection.filter(v => v.listed)
    const [chosen, setChosen] = useState(null)
    return <div className="swap">
        <h2 id="modal-heading">Предложить обмен</h2>
        <small>Получаю от @{target.owner}</small>
        <Album vinyl={target}/>
        {available.length ? <>
            <small>Что отдадите взамен?</small>
            <div className="selection">
                {available.map(v => <button key={v.id} aria-pressed={chosen === v.id} onClick={() => setChosen(v.id)}>
                    <Album vinyl={v}/>
                </button>)}
            </div>
            <button className="primary" disabled={!chosen || busy}
                    onClick={() => onSubmit({offeredId: chosen, requestedId: target.id})}>Отправить предложение</button>
        </> : <>
            <p>Добавьте пластинку или выставьте одну со своей полки.</p>
            <AddButton onClick={add}/>
        </>}
    </div>
}
