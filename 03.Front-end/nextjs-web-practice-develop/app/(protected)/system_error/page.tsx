import Link from 'next/link';

export default function SystemErrorPage() {
  return (
    <div className="notification-box">
      <h1 className="title note-err">Error message</h1>
      <div className="notification-box-btn">
        <Link className="btn btn-primary btn-sm" href="/employees/adm002">
          OK
        </Link>
      </div>
    </div>
  );
}