import {useState} from 'react'
import {ArrowRight} from 'lucide-react'
import {Album} from './Vinyl'

const statuses = {
    PENDING: 'На рассмотрении', ACCEPTED: 'Обмен состоялся', DECLINED: 'Отклонено',
    CANCELLED: 'Отозвано', EXPIRED: 'Пластинка больше недоступна'
}

export default function Offers({offers, username, change, busy}) {
    const [tab, setTab] = useState('in')
    const visible = offers.filter(offer => {
        if (tab === 'history') return offer.status !== 'PENDING'
        return offer.status === 'PENDING' && (tab === 'in' ? offer.recipient : offer.sender) === username
    })

    return <>
        <div className="genres">
            {Object.entries({in: 'Входящие', out: 'Исходящие', history: 'История'}).map(([key, name]) =>
                <button key={key} aria-pressed={key === tab} onClick={() => setTab(key)}>{name}</button>
            )}
        </div>
        {!visible.length && <p className="empty">Здесь пока нет предложений</p>}
        {visible.map(offer => {
            const incoming = offer.recipient === username
            const other = incoming ? offer.sender : offer.recipient
            const date = new Date(offer.createdAt).toLocaleDateString('ru-RU')
            return <article className="offer" key={offer.id}>
                <div className="meta">@{other} · {date} · {statuses[offer.status]}</div>
                <div className="pair">
                    <div><small>Отдаю</small><Album vinyl={incoming ? offer.requested : offer.offered}/></div>
                    <ArrowRight/>
                    <div><small>Получаю</small><Album vinyl={incoming ? offer.offered : offer.requested}/></div>
                    {tab === 'in' && <div className="buttons">
                        <button className="primary" disabled={busy} onClick={() => change(offer.id, 'accept')}>Принять</button>
                        <button className="action" disabled={busy} onClick={() => change(offer.id, 'decline')}>Отклонить</button>
                    </div>}
                    {tab === 'out' && <button className="action" disabled={busy}
                        onClick={() => change(offer.id, 'cancel')}>Отозвать</button>}
                </div>
            </article>
        })}
    </>
}
