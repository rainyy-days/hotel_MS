import React, { useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  BedDouble,
  Building2,
  CalendarCheck,
  ChevronLeft,
  ChevronRight,
  Edit3,
  Hotel,
  LogOut,
  Plus,
  ReceiptText,
  RefreshCw,
  Trash2,
  UserRound
} from 'lucide-react';
import './styles.css';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
const BOOKING_PAGE_SIZE = 5;
const DEFAULT_PAGE = {
  number: 0,
  size: BOOKING_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true
};

function App() {
  const [auth, setAuth] = useState(() => {
    const stored = localStorage.getItem('hotel-ms-auth');
    return stored ? JSON.parse(stored) : null;
  });

  function saveAuth(value) {
    setAuth(value);
    if (value) {
      localStorage.setItem('hotel-ms-auth', JSON.stringify(value));
    } else {
      localStorage.removeItem('hotel-ms-auth');
    }
  }

  const api = useMemo(() => createApi(auth?.token), [auth?.token]);

  if (!auth) {
    return <AuthScreen onAuth={saveAuth} />;
  }

  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">
          <Hotel size={28} />
          <div>
            <strong>Hotel MS</strong>
            <span>{auth.role}</span>
          </div>
        </div>
        <div className="user-pill">
          <UserRound size={18} />
          <span>{auth.name}</span>
        </div>
        <button className="ghost-button" onClick={() => saveAuth(null)}>
          <LogOut size={17} />
          Logout
        </button>
      </aside>

      <main className="workspace">
        {auth.role === 'ADMIN' ? (
          <AdminView api={api} />
        ) : (
          <CustomerView api={api} />
        )}
      </main>
    </div>
  );
}

function createApi(token) {
  return async function api(path, options = {}) {
    const headers = {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    };
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers
    });

    if (response.status === 204) {
      return null;
    }

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
      const message = data?.messages?.join(', ') || data?.message || 'Request failed';
      throw new Error(message);
    }

    return data;
  };
}

function asList(data) {
  if (Array.isArray(data)) {
    return data;
  }
  return data?.content || [];
}

function pageInfo(data) {
  if (!data || Array.isArray(data)) {
    return DEFAULT_PAGE;
  }
  return {
    number: data.number ?? 0,
    size: data.size ?? BOOKING_PAGE_SIZE,
    totalElements: data.totalElements ?? 0,
    totalPages: data.totalPages ?? 0,
    first: data.first ?? true,
    last: data.last ?? true
  };
}

function AuthScreen({ onAuth }) {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    role: 'CUSTOMER'
  });
  const [status, setStatus] = useState('');
  const api = useMemo(() => createApi(), []);

  async function submit(event) {
    event.preventDefault();
    setStatus('');
    try {
      const path = mode === 'login' ? '/users/login' : '/users/register';
      const payload = mode === 'login'
        ? { email: form.email, password: form.password }
        : form;
      const auth = await api(path, {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      onAuth(auth);
    } catch (error) {
      setStatus(error.message);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-panel">
        <div className="auth-heading">
          <Hotel size={34} />
          <div>
            <h1>Hotel MS</h1>
            <p>Booking Management</p>
          </div>
        </div>

        <div className="segmented">
          <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
          <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
        </div>

        <form onSubmit={submit} className="form-grid">
          {mode === 'register' && (
            <label>
              Name
              <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required />
            </label>
          )}
          <label>
            Email
            <input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} required />
          </label>
          <label>
            Password
            <input type="password" minLength="6" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} required />
          </label>
          {mode === 'register' && (
            <label>
              Role
              <select value={form.role} onChange={(event) => setForm({ ...form, role: event.target.value })}>
                <option value="CUSTOMER">Customer</option>
                <option value="ADMIN">Admin</option>
              </select>
            </label>
          )}
          {status && <p className="alert">{status}</p>}
          <button className="primary-button" type="submit">
            <UserRound size={17} />
            {mode === 'login' ? 'Login' : 'Create account'}
          </button>
        </form>
      </section>
    </main>
  );
}

function CustomerView({ api }) {
  const [hotels, setHotels] = useState([]);
  const [rooms, setRooms] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [bookingPage, setBookingPage] = useState(DEFAULT_PAGE);
  const [bookingPageNumber, setBookingPageNumber] = useState(0);
  const [selectedHotel, setSelectedHotel] = useState('');
  const [bookingForm, setBookingForm] = useState({ roomId: '', checkIn: '', checkOut: '' });
  const [bill, setBill] = useState(null);
  const [status, setStatus] = useState('');

  useEffect(() => {
    loadHotels();
    loadBookings(0);
  }, []);

  useEffect(() => {
    if (selectedHotel) {
      api(`/hotels/${selectedHotel}/rooms`).then((data) => setRooms(asList(data))).catch(showError);
    } else {
      setRooms([]);
    }
  }, [selectedHotel]);

  function showError(error) {
    setStatus(error.message);
  }

  async function loadHotels() {
    try {
      setHotels(asList(await api('/hotels')));
    } catch (error) {
      showError(error);
    }
  }

  async function loadBookings(page = bookingPageNumber) {
    try {
      const data = await api(`/bookings/my?page=${page}&size=${BOOKING_PAGE_SIZE}&sort=createdAt,desc`);
      setBookings(asList(data));
      setBookingPage(pageInfo(data));
      setBookingPageNumber(page);
    } catch (error) {
      showError(error);
    }
  }

  async function bookRoom(event) {
    event.preventDefault();
    setStatus('');
    try {
      await api('/bookings', {
        method: 'POST',
        body: JSON.stringify({ ...bookingForm, roomId: Number(bookingForm.roomId) })
      });
      setBookingForm({ roomId: '', checkIn: '', checkOut: '' });
      await loadBookings(0);
      setStatus('Booking confirmed');
    } catch (error) {
      showError(error);
    }
  }

  async function cancelBooking(id) {
    setStatus('');
    try {
      await api(`/bookings/${id}`, { method: 'DELETE' });
      await loadBookings(bookingPageNumber);
      setStatus('Booking cancelled');
    } catch (error) {
      showError(error);
    }
  }

  async function viewBill(bookingId) {
    setStatus('');
    try {
      setBill(await api(`/billings/${bookingId}`));
    } catch (error) {
      showError(error);
    }
  }

  return (
    <div className="content-grid">
      <section className="panel span-2">
        <PanelTitle icon={<Building2 size={20} />} title="Hotels" action={<IconButton title="Refresh" onClick={loadHotels} icon={<RefreshCw size={16} />} />} />
        <div className="hotel-grid">
          {hotels.map((hotel) => (
            <button
              key={hotel.id}
              className={`hotel-tile ${String(hotel.id) === String(selectedHotel) ? 'selected' : ''}`}
              onClick={() => setSelectedHotel(hotel.id)}
            >
              <strong>{hotel.name}</strong>
              <span>{hotel.location}</span>
            </button>
          ))}
        </div>
      </section>

      <section className="panel">
        <PanelTitle icon={<CalendarCheck size={20} />} title="Book Room" />
        <form className="form-grid" onSubmit={bookRoom}>
          <label>
            Room
            <select value={bookingForm.roomId} onChange={(event) => setBookingForm({ ...bookingForm, roomId: event.target.value })} required>
              <option value="">Select room</option>
              {rooms.map((room) => (
                <option key={room.id} value={room.id}>
                  {room.roomType} - {formatMoney(room.price)}
                </option>
              ))}
            </select>
          </label>
          <div className="two-columns">
            <label>
              Check-in
              <input type="date" value={bookingForm.checkIn} onChange={(event) => setBookingForm({ ...bookingForm, checkIn: event.target.value })} required />
            </label>
            <label>
              Check-out
              <input type="date" value={bookingForm.checkOut} onChange={(event) => setBookingForm({ ...bookingForm, checkOut: event.target.value })} required />
            </label>
          </div>
          <button className="primary-button" type="submit">
            <CalendarCheck size={17} />
            Confirm booking
          </button>
        </form>
      </section>

      <section className="panel span-3">
        <PanelTitle icon={<BedDouble size={20} />} title="Booking History" action={<IconButton title="Refresh" onClick={() => loadBookings(bookingPageNumber)} icon={<RefreshCw size={16} />} />} />
        <BookingSummary page={bookingPage} label="bookings" />
        <BookingTable bookings={bookings} onCancel={cancelBooking} onBill={viewBill} />
        <Pagination page={bookingPage} onPageChange={loadBookings} label="bookings" />
      </section>

      {bill && (
        <section className="panel">
          <PanelTitle icon={<ReceiptText size={20} />} title="Bill" />
          <dl className="bill">
            <div><dt>Booking</dt><dd>#{bill.bookingId}</dd></div>
            <div><dt>Amount</dt><dd>{formatMoney(bill.amount)}</dd></div>
            <div><dt>Generated</dt><dd>{new Date(bill.generatedAt).toLocaleString()}</dd></div>
          </dl>
        </section>
      )}

      {status && <p className="toast">{status}</p>}
    </div>
  );
}

function AdminView({ api }) {
  const [hotels, setHotels] = useState([]);
  const [rooms, setRooms] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [bookingPage, setBookingPage] = useState(DEFAULT_PAGE);
  const [bookingPageNumber, setBookingPageNumber] = useState(0);
  const [selectedHotel, setSelectedHotel] = useState('');
  const [hotelForm, setHotelForm] = useState({ id: null, name: '', location: '' });
  const [roomForm, setRoomForm] = useState({ id: null, roomType: '', price: '', availableRooms: 1, available: true });
  const [status, setStatus] = useState('');

  useEffect(() => {
    refreshAll();
  }, []);

  useEffect(() => {
    if (selectedHotel) {
      loadRooms(selectedHotel);
    } else {
      setRooms([]);
    }
  }, [selectedHotel]);

  async function refreshAll() {
    await Promise.all([loadHotels(), loadBookings()]);
  }

  function showError(error) {
    setStatus(error.message);
  }

  async function loadHotels() {
    try {
      const data = asList(await api('/hotels'));
      setHotels(data);
      if (!selectedHotel && data.length) {
        setSelectedHotel(data[0].id);
      }
    } catch (error) {
      showError(error);
    }
  }

  async function loadRooms(hotelId) {
    try {
      setRooms(asList(await api(`/hotels/${hotelId}/rooms`)));
    } catch (error) {
      showError(error);
    }
  }

  async function loadBookings(page = bookingPageNumber) {
    try {
      const data = await api(`/bookings?page=${page}&size=${BOOKING_PAGE_SIZE}&sort=createdAt,desc`);
      setBookings(asList(data));
      setBookingPage(pageInfo(data));
      setBookingPageNumber(page);
    } catch (error) {
      showError(error);
    }
  }

  async function saveHotel(event) {
    event.preventDefault();
    setStatus('');
    try {
      const path = hotelForm.id ? `/hotels/${hotelForm.id}` : '/hotels';
      const method = hotelForm.id ? 'PUT' : 'POST';
      await api(path, {
        method,
        body: JSON.stringify({ name: hotelForm.name, location: hotelForm.location })
      });
      setHotelForm({ id: null, name: '', location: '' });
      await loadHotels();
      setStatus('Hotel saved');
    } catch (error) {
      showError(error);
    }
  }

  async function deleteHotel(id) {
    setStatus('');
    try {
      await api(`/hotels/${id}`, { method: 'DELETE' });
      if (String(selectedHotel) === String(id)) {
        setSelectedHotel('');
      }
      await loadHotels();
      setStatus('Hotel deleted');
    } catch (error) {
      showError(error);
    }
  }

  async function saveRoom(event) {
    event.preventDefault();
    setStatus('');
    try {
      const payload = {
        hotelId: Number(selectedHotel),
        roomType: roomForm.roomType,
        price: Number(roomForm.price),
        availableRooms: Number(roomForm.availableRooms),
        available: roomForm.available
      };
      const path = roomForm.id ? `/rooms/${roomForm.id}` : '/rooms';
      const method = roomForm.id ? 'PUT' : 'POST';
      await api(path, { method, body: JSON.stringify(payload) });
      setRoomForm({ id: null, roomType: '', price: '', availableRooms: 1, available: true });
      await loadRooms(selectedHotel);
      setStatus('Room saved');
    } catch (error) {
      showError(error);
    }
  }

  async function deleteRoom(id) {
    setStatus('');
    try {
      await api(`/rooms/${id}`, { method: 'DELETE' });
      await loadRooms(selectedHotel);
      setStatus('Room deleted');
    } catch (error) {
      showError(error);
    }
  }

  return (
    <div className="content-grid">
      <section className="panel">
        <PanelTitle icon={<Building2 size={20} />} title="Hotel Management" />
        <form className="form-grid" onSubmit={saveHotel}>
          <label>
            Name
            <input value={hotelForm.name} onChange={(event) => setHotelForm({ ...hotelForm, name: event.target.value })} required />
          </label>
          <label>
            Location
            <input value={hotelForm.location} onChange={(event) => setHotelForm({ ...hotelForm, location: event.target.value })} required />
          </label>
          <button className="primary-button" type="submit">
            <Plus size={17} />
            {hotelForm.id ? 'Update hotel' : 'Add hotel'}
          </button>
        </form>
      </section>

      <section className="panel span-2">
        <PanelTitle icon={<Hotel size={20} />} title="Hotels" action={<IconButton title="Refresh" onClick={loadHotels} icon={<RefreshCw size={16} />} />} />
        <div className="data-list">
          {hotels.map((hotel) => (
            <div className={`list-row ${String(selectedHotel) === String(hotel.id) ? 'selected' : ''}`} key={hotel.id}>
              <button className="row-main" onClick={() => setSelectedHotel(hotel.id)}>
                <strong>{hotel.name}</strong>
                <span>{hotel.location}</span>
              </button>
              <IconButton title="Edit" icon={<Edit3 size={15} />} onClick={() => setHotelForm(hotel)} />
              <IconButton title="Delete" icon={<Trash2 size={15} />} onClick={() => deleteHotel(hotel.id)} danger />
            </div>
          ))}
        </div>
      </section>

      <section className="panel">
        <PanelTitle icon={<BedDouble size={20} />} title="Room Types" />
        <form className="form-grid" onSubmit={saveRoom}>
          <label>
            Hotel
            <select value={selectedHotel} onChange={(event) => setSelectedHotel(event.target.value)} required>
              <option value="">Select hotel</option>
              {hotels.map((hotel) => (
                <option key={hotel.id} value={hotel.id}>{hotel.name}</option>
              ))}
            </select>
          </label>
          <label>
            Room type
            <input value={roomForm.roomType} onChange={(event) => setRoomForm({ ...roomForm, roomType: event.target.value })} required />
          </label>
          <div className="two-columns">
            <label>
              Price
              <input type="number" min="1" step="0.01" value={roomForm.price} onChange={(event) => setRoomForm({ ...roomForm, price: event.target.value })} required />
            </label>
            <label>
              Rooms
              <input type="number" min="1" value={roomForm.availableRooms} onChange={(event) => setRoomForm({ ...roomForm, availableRooms: event.target.value })} required />
            </label>
          </div>
          <label className="check-line">
            <input type="checkbox" checked={roomForm.available} onChange={(event) => setRoomForm({ ...roomForm, available: event.target.checked })} />
            Available
          </label>
          <button className="primary-button" type="submit">
            <Plus size={17} />
            {roomForm.id ? 'Update room' : 'Add room'}
          </button>
        </form>
      </section>

      <section className="panel span-2">
        <PanelTitle icon={<BedDouble size={20} />} title="Rooms" />
        <div className="data-list">
          {rooms.map((room) => (
            <div className="list-row" key={room.id}>
              <button className="row-main" onClick={() => setRoomForm({
                id: room.id,
                roomType: room.roomType,
                price: room.price,
                availableRooms: room.availableRooms,
                available: room.available
              })}>
                <strong>{room.roomType}</strong>
                <span>{formatMoney(room.price)} - {room.availableRooms} rooms - {room.available ? 'Open' : 'Closed'}</span>
              </button>
              <IconButton title="Delete" icon={<Trash2 size={15} />} onClick={() => deleteRoom(room.id)} danger />
            </div>
          ))}
        </div>
      </section>

      <section className="panel span-3">
        <PanelTitle icon={<CalendarCheck size={20} />} title="All Bookings" action={<IconButton title="Refresh" onClick={() => loadBookings(bookingPageNumber)} icon={<RefreshCw size={16} />} />} />
        <BookingSummary page={bookingPage} label="bookings" extra={`Customers shown: ${new Set(bookings.map((booking) => booking.customerName)).size}`} />
        <BookingTable bookings={bookings} />
        <Pagination page={bookingPage} onPageChange={loadBookings} label="bookings" />
      </section>

      {status && <p className="toast">{status}</p>}
    </div>
  );
}

function BookingSummary({ page, label, extra }) {
  return (
    <div className="booking-summary">
      <span>Total {label}: {page.totalElements}</span>
      {extra && <span>{extra}</span>}
    </div>
  );
}

function BookingTable({ bookings, onCancel, onBill }) {
  if (!bookings.length) {
    return <div className="empty">No bookings found</div>;
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Customer</th>
            <th>Hotel</th>
            <th>Room</th>
            <th>Dates</th>
            <th>Status</th>
            {(onCancel || onBill) && <th></th>}
          </tr>
        </thead>
        <tbody>
          {bookings.map((booking) => (
            <tr key={booking.id}>
              <td>{booking.customerName}</td>
              <td>{booking.hotelName}</td>
              <td>{booking.roomType}</td>
              <td>{booking.checkIn} to {booking.checkOut}</td>
              <td><span className={`status ${booking.status.toLowerCase()}`}>{booking.status}</span></td>
              {(onCancel || onBill) && (
                <td className="actions-cell">
                  {onBill && <IconButton title="Bill" icon={<ReceiptText size={15} />} onClick={() => onBill(booking.id)} />}
                  {onCancel && booking.status !== 'CANCELLED' && (
                    <IconButton title="Cancel" icon={<Trash2 size={15} />} onClick={() => onCancel(booking.id)} danger />
                  )}
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

//.........pagination........... 
function Pagination({ page, onPageChange, label }) {
  const totalPages = Math.max(page.totalPages || 0, 1);
  const currentPage = Math.min((page.number || 0) + 1, totalPages);
  const previousPage = Math.max((page.number || 0) - 1, 0);
  const nextPage = Math.min((page.number || 0) + 1, totalPages - 1);

  return (
    <div className="pager">
      <span>Page {currentPage} of {totalPages} - {page.totalElements} {label}</span>
      <div>
        <IconButton title="Previous page" icon={<ChevronLeft size={15} />} onClick={() => onPageChange(previousPage)} disabled={page.first || page.totalPages === 0} />
        <IconButton title="Next page" icon={<ChevronRight size={15} />} onClick={() => onPageChange(nextPage)} disabled={page.last || page.totalPages === 0} />
      </div>
    </div>
  );
}

function PanelTitle({ icon, title, action }) {
  return (
    <div className="panel-title">
      <div>
        {icon}
        <h2>{title}</h2>
      </div>
      {action}
    </div>
  );
}

function IconButton({ title, icon, onClick, danger = false, disabled = false }) {
  return (
    <button className={`icon-button ${danger ? 'danger' : ''}`} type="button" onClick={onClick} title={title} aria-label={title} disabled={disabled}>
      {icon}
    </button>
  );
}

function formatMoney(value) {
  return new Intl.NumberFormat(undefined, {
    style: 'currency',
    currency: 'USD'
  }).format(Number(value || 0));
}

createRoot(document.getElementById('root')).render(<App />);
