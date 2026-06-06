import { Search, Bell } from 'lucide-react';

export default function TopBar({ title, subtitle }) {
  return (
    <div className="top-bar">
      <div className="top-bar-left">
        <h2>{title}</h2>
        <p>{subtitle}</p>
      </div>
      <div className="top-bar-right">
        <div className="search-box">
          <Search />
          <input type="text" placeholder="Tìm kiếm..." />
        </div>
        <button className="icon-btn">
          <Bell size={18} />
          <span className="badge">3</span>
        </button>
      </div>
    </div>
  );
}
