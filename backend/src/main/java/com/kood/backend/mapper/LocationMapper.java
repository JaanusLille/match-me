// package com.kood.backend.mapper;

// import org.locationtech.jts.geom.Coordinate;
// import org.locationtech.jts.geom.GeometryFactory;
// import org.locationtech.jts.geom.Point;

// import com.kood.backend.dto.LocationDTO;
// import com.kood.backend.dto.LocationPoint;
// import com.kood.backend.entity.LocationData;

// public interface LocationMapper {
//     // static because there will be only one of these methods
//     public static LocationDTO toDTO(LocationData entity) {
//         if (entity == null) {
//             return null;
//         }
//         LocationPoint point = new LocationPoint(0, 0);
//         point.setLatitude(entity.getPoint().getX());
//         point.setLongitude(entity.getPoint().getY());

//         return LocationDTO.builder()
//                 .id(entity.getId())
//                 .point(point)
//                 .accuracy(entity.getAccuracy())
//                 .timestamp(entity.getTimestamp())
//                 .build();
//     }

//     public static LocationData toEntity(LocationDTO locationDTO) {
//         if (locationDTO == null) {
//             return null;
//         }
//         LocationData location = new LocationData();
//         location.setId(locationDTO.getId());
//         LocationPoint coords = locationDTO.getPoint();
//         Coordinate coordinate = new Coordinate(coords.getLatitude(), coords.getLongitude());
//         Point point = new GeometryFactory().createPoint(coordinate);
//         point.setSRID(4326);
//         location.setPoint(point);
//         location.setAccuracy(locationDTO.getAccuracy());
//         location.setTimestamp(locationDTO.getTimestamp());
//         return location;
//     }

// }
