import {useEffect, useState} from 'react'
import {createRoot} from 'react-dom/client'
import {ArrowLeftRight, ChevronLeft, ChevronRight, Disc3, LayoutGrid, Library, LogOut, UserRound} from 'lucide-react'
import {api} from './api'
import {Filters, VinylCard, AddButton, Album} from './Vinyl'
import {AddForm, AuthForm, Modal, SwapForm} from './Forms'
import Offers from './Offers'
import '@fontsource-variable/onest'
import './style.css'
import './sleeves.css'

const tabs = [
    {key: 'catalog', label: 'Каталог', icon: LayoutGrid},
    {key: 'shelf', label: 'Моя полка', icon: Library},
    {key: 'offers', label: 'Обмены', icon: ArrowLeftRight}
]

function App() {
    const [username, setUsername] = useState(sessionStorage.getItem('username'))
    const [demo, setDemo] = useState(false)
    const [section, setSection] = useState('catalog')
    const [catalog, setCatalog] = useState({content: [], totalPages: 0})
    const [collection, setCollection] = useState([])
    const [offers, setOffers] = useState([])
    const [query, setQuery] = useState('')
    const [genre, setGenre] = useState('')
    const [page, setPage] = useState(0)
    const [modal, setModal] = useState(null)
    const [busy, setBusy] = useState(false)
    const [loading, setLoading] = useState(true)
    const [revision, setRevision] = useState(0)
    const [error, setError] = useState('')
    const [notice, setNotice] = useState('')
    const mine = section === 'shelf'
    const vinyls = mine ? collection : catalog.content
    const incoming = offers.filter(o => o.recipient === username && o.status === 'PENDING').length

    useEffect(() => {
        api('demo').then(setDemo).catch(() => setDemo(false))
    }, [])

    useEffect(() => {
        if (!notice) return
        const timer = setTimeout(() => setNotice(''), 3500)
        return () => clearTimeout(timer)
    }, [notice])

    useEffect(() => {
        const controller = new AbortController()
        const {signal} = controller
        setLoading(true)
        const timer = setTimeout(async () => {
            try {
                const params = new URLSearchParams({search: query.trim(), page})
                if (genre) params.set('genre', genre)
                const data = await api('vinyl?' + params, {signal})
                if (signal.aborted) return
                if (page > 0 && !data.content.length) setPage(Math.max(0, data.totalPages - 1))
                setCatalog(data)
            } catch (e) {
                if (!signal.aborted) handleError(e)
            } finally {
                if (!signal.aborted) setLoading(false)
            }
        }, query ? 220 : 0)
        return () => {
            clearTimeout(timer)
            controller.abort()
        }
    }, [query, genre, page, username, revision])

    useEffect(() => {
        if (!username) return
        const controller = new AbortController()
        const {signal} = controller
        async function refresh() {
            try {
                const [shelf, list] = await Promise.all([api('vinyl/mine', {signal}), api('offer', {signal})])
                if (!signal.aborted) {
                    setCollection(shelf)
                    setOffers(list)
                }
            } catch (e) {
                if (!signal.aborted) handleError(e)
            }
        }
        refresh()
        const timer = setInterval(refresh, 20000)
        return () => {
            clearInterval(timer)
            controller.abort()
        }
    }, [username, revision, section])

    function open(next) {
        setError('')
        setModal(next)
    }

    function navigate(key) {
        if (!username && key !== 'catalog') {
            open({type: 'auth', next: key})
            return
        }
        open(null)
        setSection(key)
        setRevision(n => n + 1)
        window.scrollTo(0, 0)
    }

    function logout() {
        sessionStorage.removeItem('token')
        sessionStorage.removeItem('username')
        setUsername(null)
        setOffers([])
        setCollection([])
        setNotice('')
        navigate('catalog')
    }

    function handleError(e) {
        if (e.status === 401 && sessionStorage.getItem('token')) {
            logout()
            open({type: 'auth'})
            setError('Войдите ещё раз')
            return
        }
        setError(e.status ? e.message : 'Нет связи с сервером')
        if (e.status === 409) setRevision(n => n + 1)
    }

    async function submit(task) {
        setBusy(true)
        setError('')
        try {
            await task()
        } catch (e) {
            handleError(e)
        } finally {
            setBusy(false)
        }
    }

    function auth(path, body) {
        submit(async () => {
            const data = await api('auth/' + path, {method: 'POST', body})
            sessionStorage.setItem('token', data.token)
            sessionStorage.setItem('username', data.username)
            setUsername(data.username)
            setPage(0)
            if (modal.next === 'add') open({type: 'add'})
            else if (modal.vinyl && modal.vinyl.owner !== data.username) open({type: 'swap', vinyl: modal.vinyl})
            else {
                setSection(modal.next || 'catalog')
                open(null)
            }
        })
    }

    function save(path, body, message, next) {
        submit(async () => {
            await api(path, {method: 'POST', body})
            setNotice(message)
            navigate(next)
        })
    }

    function change(path, message) {
        submit(async () => {
            await api(path, {method: 'PATCH'})
            open(null)
            setRevision(n => n + 1)
            setNotice(message)
        })
    }

    function turn(to) {
        setPage(to)
        window.scrollTo(0, 0)
    }

    const add = () => open(username ? {type: 'add'} : {type: 'auth', next: 'add'})

    return <>
        <header>
            <div className="container bar">
                <button className="brand" onClick={() => navigate('catalog')}><img src="/vinyl.svg" alt=""/>VinylSwap</button>
                <nav>
                    {tabs.map(({key, label, icon: Icon}) => <button key={key} aria-pressed={section === key}
                        onClick={() => navigate(key)}><Icon size={17}/>{label}
                        {key === 'offers' && incoming > 0 && <span className="badge">{incoming}</span>}
                    </button>)}
                </nav>
                {username ? <div className="account">
                    <span>@{username}</span><button aria-label="Выйти" title="Выйти" onClick={logout}><LogOut size={18}/></button>
                </div> : <button className="login" onClick={() => open({type: 'auth'})}><UserRound size={17}/>Войти</button>}
            </div>
        </header>
        <main className="container">
            <div className="heading">
                <h1>{mine ? 'Моя полка' : section === 'offers' ? 'Обмены' : 'Каталог винила'}</h1>
                {section !== 'offers' && <AddButton onClick={add}/>}
            </div>
            {section === 'catalog' && <Filters query={query} genre={genre}
                setQuery={text => { setQuery(text); setPage(0) }}
                setGenre={key => { setGenre(key); setPage(0) }}/>}
            {!modal && error && <p role="alert">{error}</p>}
            {section === 'offers' ? <Offers offers={offers} username={username} busy={busy}
                change={(id, action) => change('offer/' + id + '/' + action, {
                    accept: 'Обмен состоялся. Пластинка на вашей полке', decline: 'Предложение отклонено',
                    cancel: 'Предложение отозвано'
                }[action])}/> : <>
                <div className="grid" aria-busy={loading}>
                    {vinyls.map(vinyl => <VinylCard key={vinyl.id} vinyl={vinyl} mine={mine} onClick={() =>
                        open({type: mine ? 'listing' : username ? 'swap' : 'auth', vinyl})}/>)}
                </div>
                {!loading && !vinyls.length && !error && <div className="empty">
                    <Disc3 size={42}/>
                    {mine ? 'На полке пока пусто. Добавьте первую пластинку.' : 'Пластинок по этому запросу нет'}
                    {!mine && (query || genre) && <button className="action" onClick={() => {
                        setQuery(''); setGenre(''); setPage(0)
                    }}>Сбросить фильтры</button>}
                </div>}
                {!mine && catalog.totalPages > 1 && <div className="pagination">
                    <button disabled={!page} aria-label="Назад" onClick={() => turn(page - 1)}><ChevronLeft/></button>
                    {page + 1} из {catalog.totalPages}
                    <button disabled={page >= catalog.totalPages - 1} aria-label="Дальше" onClick={() => turn(page + 1)}>
                        <ChevronRight/>
                    </button>
                </div>}
            </>}
        </main>
        {notice && <div role="status">{notice}</div>}
        {modal && <Modal close={() => !busy && open(null)} error={error}>
            {modal.type === 'auth' && <AuthForm demo={demo} busy={busy} onSubmit={auth} resetError={() => setError('')}/>}
            {modal.type === 'add' && <AddForm busy={busy} onSubmit={body => save('vinyl', body, 'Пластинка добавлена', 'shelf')}/>}
            {modal.type === 'swap' && <SwapForm target={modal.vinyl} collection={collection} busy={busy} add={add}
                onSubmit={body => save('offer', body, 'Предложение отправлено', 'catalog')}/>}
            {modal.type === 'listing' && <div className="swap">
                <h2 id="modal-heading">{modal.vinyl.listed ? 'Снять с обмена?' : 'Выставить на обмен?'}</h2>
                <Album vinyl={modal.vinyl}/>
                <p>{modal.vinyl.listed ? 'Все открытые предложения по этой пластинке закроются.' :
                    'Другие коллекционеры смогут предложить обмен.'}</p>
                <button className="primary" disabled={busy} onClick={() =>
                    change('vinyl/' + modal.vinyl.id + '?listed=' + !modal.vinyl.listed, 'Полка обновлена')}>
                    {modal.vinyl.listed ? 'Снять с обмена' : 'Выставить'}
                </button>
            </div>}
        </Modal>}
    </>
}

createRoot(document.getElementById('root')).render(<App/>)
