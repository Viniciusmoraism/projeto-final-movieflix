package com.ada.movieflix.etl;

import java.util.List;

public record EtlReport(
        int moviesRead,
        int usersRead,
        int ratingsRead,
        int moviesLoaded,
        int usersLoaded,
        int ratingsLoaded,
        int invalidRecords,
        List<String> warnings
) {
}
