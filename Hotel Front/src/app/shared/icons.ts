import { Component, input } from '@angular/core';
import {
  LucideDynamicIcon,
  LucideIcon,
  LucideLayoutDashboard as LayoutDashboard,
  LucideCalendarDays as CalendarDays,
  LucideCalendarCheck as CalendarCheck,
  LucideKeyRound as KeyRound,
  LucideUsers as Users,
  LucideConciergeBell as ConciergeBell,
  LucideReceiptText as ReceiptText,
  LucideBedDouble as BedDouble,
  LucideLayers as Layers,
  LucideCoffee as Coffee,
  LucidePackage as Package,
  LucideUserCog as UserCog,
  LucideCircleUserRound as CircleUserRound,
  LucideLogOut as LogOut,
  LucideLogIn as LogIn,
  LucideSearch as Search,
  LucideChevronLeft as ChevronLeft,
  LucideChevronRight as ChevronRight,
  LucideChevronDown as ChevronDown,
  LucideX as X,
  LucidePlus as Plus,
  LucideEye as Eye,
  LucideEyeOff as EyeOff,
  LucideArrowRight as ArrowRight,
  LucideMenu as Menu,
  LucideArrowUpRight as ArrowUpRight,
  LucideWallet as Wallet,
  LucideChartNoAxesCombined as ChartNoAxesCombined,
  LucideBell as Bell,
  LucideRefreshCw as RefreshCw,
  LucideMail as Mail,
  LucideLockKeyhole as LockKeyhole,
  LucideCheck as Check,
  LucideCircleAlert as CircleAlert,
  LucideCircleCheck as CircleCheck,
  LucidePencil as Pencil,
  LucideTrash2 as Trash2,
  LucidePrinter as Printer,
  LucideSlidersHorizontal as SlidersHorizontal,
  LucideCalendarClock as CalendarClock,
  LucideBuilding2 as Building2,
  LucideUserRound as UserRound,
  LucideBadgeCheck as BadgeCheck,
  LucideArrowDownToLine as ArrowDownToLine,
  LucideMonitor as Monitor,
  LucideListFilter as ListFilter,
  LucideInfo as Info,
  LucideDoorOpen as DoorOpen,
} from '@lucide/angular';
const glyphs: Record<string, LucideIcon> = {
  LayoutDashboard,
  CalendarDays,
  CalendarCheck,
  KeyRound,
  Users,
  ConciergeBell,
  ReceiptText,
  BedDouble,
  Layers,
  Coffee,
  Package,
  UserCog,
  CircleUserRound,
  LogOut,
  LogIn,
  Search,
  ChevronLeft,
  ChevronRight,
  ChevronDown,
  X,
  Plus,
  Eye,
  EyeOff,
  ArrowRight,
  Menu,
  ArrowUpRight,
  Wallet,
  ChartNoAxesCombined,
  Bell,
  RefreshCw,
  Mail,
  LockKeyhole,
  Check,
  CircleAlert,
  CircleCheck,
  Pencil,
  Trash2,
  Printer,
  SlidersHorizontal,
  CalendarClock,
  Building2,
  UserRound,
  BadgeCheck,
  ArrowDownToLine,
  Monitor,
  ListFilter,
  Info,
  DoorOpen,
};
@Component({
  selector: 'ui-icon',
  imports: [LucideDynamicIcon],
  template: '<svg [lucideIcon]="icons[name()]" [size]="size()" [strokeWidth]="1.8"></svg>',
  host: { 'aria-hidden': 'true' },
})
export class Icon {
  name = input.required<string>();
  size = input(19);
  readonly icons = glyphs;
}
@Component({
  selector: 'app-brand',
  template: ` <svg
      viewBox="0 0 52 47"
      width="48"
      height="44"
      fill="none"
      stroke="currentColor"
      stroke-width="2.1"
      stroke-linecap="round"
      aria-hidden="true"
    >
      <path
        d="M14 26a12 12 0 1 1 24 0M26 2v7m-11-4 3 6M6 13l6 3.5M2 24h7M37 5l-3 6m12 2-6 3.5M50 24h-7M3 30q6-4 11.5 0T26 30t11.5 0T49 30M8 36q4.5-3.5 9 0t9 0 9 0 9 0M16 42q5 3 10 0t10 0"
      />
    </svg>
    <span>GLSI Hotel<small>Hôtel & Spa</small></span>`,
})
export class Brand {}
