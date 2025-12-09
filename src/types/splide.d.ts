declare module '@splidejs/react-splide' {
  import { ComponentType } from 'react';
  import { Options } from '@splidejs/splide';
  
  export interface SplideProps {
    options?: Options;
    className?: string;
    children: React.ReactNode;
    hasTrack?: boolean;
    tag?: string;
    extensions?: Record<string, unknown>;
  }
  
  export interface SplideSlideProps {
    className?: string;
    children: React.ReactNode;
  }
  
  export const Splide: ComponentType<SplideProps>;
  export const SplideSlide: ComponentType<SplideSlideProps>;
}