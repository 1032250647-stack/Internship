$(document).ready(function () {
    // Mobile nav toggle
    $("#navToggleBtn").on("click", function () {
        $("#navLinks").toggleClass("open");
    });

    // Confirmation prompts for destructive or state-changing actions
    $(document).on("submit", "form[data-confirm]", function (e) {
        var msg = $(this).attr("data-confirm");
        if (msg && !window.confirm(msg)) {
            e.preventDefault();
        }
    });

    // Rental price estimator on Equipment Detail page
    var $estBox = $("#rentalEstimator");
    if ($estBox.length) {
        var unitPrice = parseFloat($estBox.data("unit-price")) || 0;
        var priceUnit = ($estBox.data("price-unit") || "DAY").toUpperCase();
        var deposit = parseFloat($estBox.data("deposit")) || 0;

        function updateEstimate() {
            var sVal = $("#startDatetime").val();
            var eVal = $("#endDatetime").val();
            if (!sVal || !eVal) {
                $("#estimateOutput").text("Select start and end date/time to preview estimated rental total.");
                return;
            }
            var start = new Date(sVal);
            var end = new Date(eVal);
            var diffMs = end.getTime() - start.getTime();
            if (isNaN(diffMs) || diffMs <= 0) {
                $("#estimateOutput").text("End date/time must be after start date/time.");
                return;
            }
            var minutes = Math.floor(diffMs / 60000);
            var units = 1;
            if (priceUnit === "HOUR") {
                units = Math.ceil(minutes / 60);
            } else if (priceUnit === "WEEK") {
                units = Math.ceil(minutes / (7 * 24 * 60));
            } else {
                units = Math.ceil(minutes / (24 * 60));
            }
            if (units < 1) units = 1;
            var rentalTotal = unitPrice * units;
            $("#estimateOutput").html(
                "Estimated: <strong>" + units + " " + priceUnit.toLowerCase() + (units > 1 ? "s" : "") +
                "</strong> &times; &#8377;" + unitPrice.toFixed(2) +
                " = <strong>&#8377;" + rentalTotal.toFixed(2) + "</strong>" +
                (deposit > 0 ? " (+ &#8377;" + deposit.toFixed(2) + " refundable security deposit)" : "")
            );
        }

        $("#startDatetime, #endDatetime").on("change input", updateEstimate);
    }

    // Thumbnail switcher on Equipment Detail page
    $(".thumb-btn").on("click", function () {
        var src = $(this).data("src");
        if (src) {
            $("#mainEquipImage").attr("src", src);
        }
    });
});
