export const colors = {
	navy: '#2563EB',
	blue: '#2563EB',
	teal: '#1D4ED8',
	ink: '#1E293B',
	muted: '#64748B',
	bg: '#F8FAFC',
	white: '#FFFFFF',
	border: '#E2E8F0',
	success: '#16803C',
	danger: '#DC2626',
	gold: '#D97706',
	primarySoft: '#EFF6FF',
};
export const money = (value) => `RM ${Number(value || 0).toLocaleString('en-MY', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;