package com.kood.backend.mapper;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import com.kood.backend.dto.UserLocationPoint;
import com.kood.backend.dto.UserLocationDTO;
import com.kood.backend.entity.UserLocationData;

public interface LocationMapper {
    // static because there will be only one of these methods
    public static UserLocationDTO toDTO(UserLocationData entity) {
        if (entity == null) {
            return null;
        }
        UserLocationPoint point = new UserLocationPoint(0, 0);
        point.setLatitude(entity.getPoint().getX());
        point.setLongitude(entity.getPoint().getY());

        return UserLocationDTO.builder()
                .id(entity.getId())
                .point(point)
                .accuracy(entity.getAccuracy())
                .build();
    }

    public static UserLocationData toEntity(UserLocationDTO locationDTO) {
        if (locationDTO == null) {
            return null;
        }
        UserLocationData location = new UserLocationData();
        location.setId(locationDTO.getId());
        UserLocationPoint coords = locationDTO.getPoint();
        Coordinate coordinate = new Coordinate(coords.getLatitude(), coords.getLongitude());
        Point point = new GeometryFactory().createPoint(coordinate);
        point.setSRID(4326);
        location.setPoint(point);
        location.setAccuracy(locationDTO.getAccuracy());
        return location;
    }

}
