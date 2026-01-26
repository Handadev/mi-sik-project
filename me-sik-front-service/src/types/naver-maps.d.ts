/**
 * Naver Maps API 전역 타입 확장
 * @types/navermaps 패키지 보완
 */

// MarkerClustering 타입 정의 (공식 라이브러리)
declare class MarkerClustering {
  constructor(options: MarkerClusteringOptions);

  setMap(map: naver.maps.Map | null): void;
  getMap(): naver.maps.Map | null;
  setMarkers(markers: naver.maps.Marker[]): void;
  getMarkers(): naver.maps.Marker[];
  redraw(): void;
  setMinClusterSize(size: number): void;
  setMaxZoom(zoom: number): void;
  setGridSize(size: number): void;
}

declare global {
  interface Window {
    naver: typeof naver;
    MarkerClustering: typeof MarkerClustering;
  }
}

interface MarkerClusteringOptions {
  minClusterSize?: number;
  maxZoom?: number;
  map: naver.maps.Map;
  markers: naver.maps.Marker[];
  disableClickZoom?: boolean;
  gridSize?: number;
  icons?: naver.maps.HtmlIcon[];
  indexGenerator?: number[];
  averageCenter?: boolean;
  stylingFunction?: (clusterMarker: naver.maps.Marker, count: number) => void;
}

// Naver Maps 확장 타입
declare namespace naver.maps {
  interface MapOptions {
    center: LatLng;
    zoom: number;
    minZoom?: number;
    maxZoom?: number;
    zoomControl?: boolean;
    zoomControlOptions?: ZoomControlOptions;
    mapTypeControl?: boolean;
    mapTypeControlOptions?: MapTypeControlOptions;
    scaleControl?: boolean;
    logoControl?: boolean;
    mapDataControl?: boolean;
    draggable?: boolean;
    scrollWheel?: boolean;
    keyboardShortcuts?: boolean;
  }

  interface ZoomControlOptions {
    position?: Position;
    style?: ZoomControlStyle;
  }

  interface MapTypeControlOptions {
    position?: Position;
    style?: MapTypeControlStyle;
  }

  interface MarkerOptions {
    map?: Map | null;
    position: LatLng;
    icon?: string | ImageIcon | SymbolIcon | HtmlIcon;
    shape?: MarkerShape;
    title?: string;
    cursor?: string;
    clickable?: boolean;
    draggable?: boolean;
    visible?: boolean;
    zIndex?: number;
    animation?: Animation;
  }

  interface HtmlIcon {
    content: string;
    size?: Size;
    anchor?: Point;
  }

  interface ImageIcon {
    url: string;
    size?: Size;
    scaledSize?: Size;
    origin?: Point;
    anchor?: Point;
  }

  interface InfoWindowOptions {
    content: string | HTMLElement;
    maxWidth?: number;
    backgroundColor?: string;
    borderColor?: string;
    borderWidth?: number;
    anchorSize?: Size;
    anchorColor?: string;
    pixelOffset?: Point;
    disableAnchor?: boolean;
    disableAutoPan?: boolean;
  }

  interface PointerEvent {
    coord: LatLng;
    point: Point;
    offset: Point;
    pointerEvent: MouseEvent;
    feature?: unknown;
  }
}

export {};
