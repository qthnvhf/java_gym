import { useRef, useCallback, useEffect, useState } from 'react';

/**
 * AnimatedTable - Premium animated table wrapper
 * Provides mouse-following spotlight, 3D entrance, and enhanced interactions
 */
export default function AnimatedTable({ children, className = '' }) {
  const wrapRef = useRef(null);

  const handleMouseMove = useCallback((e) => {
    if (!wrapRef.current) return;
    const rect = wrapRef.current.getBoundingClientRect();
    wrapRef.current.style.setProperty('--mx', `${e.clientX - rect.left}px`);
    wrapRef.current.style.setProperty('--my', `${e.clientY - rect.top}px`);
  }, []);

  return (
    <div
      ref={wrapRef}
      className={`animated-table-wrap ${className}`}
      onMouseMove={handleMouseMove}
    >
      {children}
    </div>
  );
}

/**
 * AnimatedRow - Table row with scroll-triggered entrance + click ripple
 */
export function AnimatedRow({ children, index = 0, onClick, className = '', ...props }) {
  const rowRef = useRef(null);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const el = rowRef.current;
    if (!el) return;
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setTimeout(() => setVisible(true), index * 60);
          observer.disconnect();
        }
      },
      { threshold: 0.1 }
    );
    observer.observe(el);
    return () => observer.disconnect();
  }, [index]);

  const handleClick = (e) => {
    const row = rowRef.current;
    if (row) {
      const rect = row.getBoundingClientRect();
      const ripple = document.createElement('span');
      ripple.className = 'table-row-ripple';
      ripple.style.left = `${e.clientX - rect.left}px`;
      ripple.style.top = `${e.clientY - rect.top}px`;
      row.style.position = 'relative';
      row.style.overflow = 'hidden';
      row.appendChild(ripple);
      setTimeout(() => ripple.remove(), 700);
    }
    onClick?.(e);
  };

  return (
    <tr
      ref={rowRef}
      className={`anim-row ${visible ? 'anim-row-visible' : ''} ${className}`}
      style={{ '--row-i': index }}
      onClick={handleClick}
      {...props}
    >
      {children}
    </tr>
  );
}
