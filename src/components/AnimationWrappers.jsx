import { useEffect, useState } from 'react';
import { useInView } from '../hooks/useAnimations';

// Page transition wrapper with slide-in + fade animation
export function PageTransition({ children }) {
  const [mounted, setMounted] = useState(false);

  useEffect(() => {
    // Small delay to trigger CSS transition
    requestAnimationFrame(() => setMounted(true));
    return () => setMounted(false);
  }, []);

  return (
    <div className={`page-transition ${mounted ? 'page-transition-active' : ''}`}>
      {children}
    </div>
  );
}

// Animate children when they scroll into view
export function AnimateOnScroll({ children, animation = 'slide-up', delay = 0, className = '' }) {
  const [ref, isInView] = useInView({ threshold: 0.1 });

  return (
    <div
      ref={ref}
      className={`scroll-animate ${animation} ${isInView ? 'scroll-animate-visible' : ''} ${className}`}
      style={{ transitionDelay: `${delay}s` }}
    >
      {children}
    </div>
  );
}

// Staggered children animation
export function StaggerChildren({ children, staggerMs = 80, className = '' }) {
  const [ref, isInView] = useInView({ threshold: 0.05 });

  return (
    <div ref={ref} className={className}>
      {Array.isArray(children) ? children.map((child, i) => (
        <div
          key={i}
          className={`stagger-item ${isInView ? 'stagger-item-visible' : ''}`}
          style={{ transitionDelay: `${i * staggerMs}ms` }}
        >
          {child}
        </div>
      )) : children}
    </div>
  );
}

// Magnetic hover effect wrapper
export function MagneticHover({ children, intensity = 0.3 }) {
  const handleMouseMove = (e) => {
    const el = e.currentTarget;
    const rect = el.getBoundingClientRect();
    const x = (e.clientX - rect.left - rect.width / 2) * intensity;
    const y = (e.clientY - rect.top - rect.height / 2) * intensity;
    el.style.transform = `translate(${x}px, ${y}px)`;
  };

  const handleMouseLeave = (e) => {
    e.currentTarget.style.transform = 'translate(0, 0)';
  };

  return (
    <div
      className="magnetic-hover"
      onMouseMove={handleMouseMove}
      onMouseLeave={handleMouseLeave}
    >
      {children}
    </div>
  );
}

// Glowing border effect
export function GlowCard({ children, color = 'var(--accent)', className = '' }) {
  return (
    <div className={`glow-card-wrapper ${className}`}>
      <div className="glow-card-border" style={{ '--glow-color': color }} />
      <div className="glow-card-content">
        {children}
      </div>
    </div>
  );
}

// Animated number display
export function AnimatedNumber({ value, suffix = '', prefix = '' }) {
  const [displayed, setDisplayed] = useState(0);

  useEffect(() => {
    let start = displayed;
    const end = typeof value === 'number' ? value : parseFloat(value) || 0;
    const duration = 1200;
    const startTime = performance.now();

    const animate = (now) => {
      const progress = Math.min((now - startTime) / duration, 1);
      const eased = 1 - Math.pow(1 - progress, 4);
      setDisplayed(Math.round(start + (end - start) * eased));
      if (progress < 1) requestAnimationFrame(animate);
    };

    requestAnimationFrame(animate);
  }, [value]);

  return <span className="animated-number">{prefix}{displayed.toLocaleString('vi-VN')}{suffix}</span>;
}
