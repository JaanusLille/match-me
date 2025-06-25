package com.kood.backend.mapper;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import com.kood.backend.dto.LocationDTOs.LocationPoint;
import com.kood.backend.dto.LocationDTOs.NamedLocationDTO;
import com.kood.backend.entity.NamedLocation;

public interface NamedLocationMapper {
    // static because there will be only one of these methods
    public static NamedLocationDTO toDTO(NamedLocation entity) {
        if (entity == null) {
            return null;
        }
        LocationPoint point = new LocationPoint(0, 0);
        point.setLongitude(entity.getPoint().getX());
        point.setLatitude(entity.getPoint().getY());

        return NamedLocationDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .timestamp(entity.getTimestamp())
                .point(point)
                .accuracy(entity.getAccuracy())
                .build();
    }

    public static NamedLocation toEntity(NamedLocationDTO NamedLocationDTO) {
        if (NamedLocationDTO == null) {
            return null;
        }
        NamedLocation location = new NamedLocation();
        location.setId(NamedLocationDTO.getId());
        LocationPoint coords = NamedLocationDTO.getPoint();
        Coordinate coordinate = new Coordinate(coords.getLongitude(), coords.getLatitude());
        Point point = new GeometryFactory().createPoint(coordinate);
        point.setSRID(4326);
        location.setPoint(point);
        location.setAccuracy(NamedLocationDTO.getAccuracy());
        return location;
    }

}
